package com.pup.taguig.myblog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MyBlogApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MvcResult doGet(String url) throws Exception {
        return mockMvc.perform(get(url).accept(MediaType.APPLICATION_JSON)).andReturn();
    }

    private MvcResult doGetParams(String url, String... params) throws Exception {
        var builder = get(url).accept(MediaType.APPLICATION_JSON);
        for (int i = 0; i < params.length; i += 2) {
            builder.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(builder).andReturn();
    }

    private MvcResult doPost(String url, Object body) throws Exception {
        return mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))).andReturn();
    }

    private MvcResult doPut(String url, Object body) throws Exception {
        return mockMvc.perform(put(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))).andReturn();
    }

    private MvcResult doDelete(String url) throws Exception {
        return mockMvc.perform(delete(url)).andReturn();
    }

    private JsonNode json(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return content.isBlank() ? objectMapper.nullNode() : objectMapper.readTree(content);
    }

    private int status(MvcResult result) {
        return result.getResponse().getStatus();
    }

    private Map<String, Object> userBody(String name, String email, Long statusId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("statusId", statusId);
        return body;
    }

    private Map<String, Object> blogBody(Long userId, Long categoryId, String title, String description, String body, List<Long> tagIds) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("categoryId", categoryId);
        payload.put("title", title);
        payload.put("description", description);
        payload.put("body", body);
        payload.put("tagIds", tagIds);
        return payload;
    }

    private Map<String, Object> commentBody(Long userId, String body) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("body", body);
        return payload;
    }

    private long createUser(String name, String email, Long statusId) throws Exception {
        MvcResult result = doPost("/api/users", userBody(name, email, statusId));
        assertEquals(201, status(result), result.getResponse().getContentAsString());
        return json(result).get("id").asLong();
    }

    private long createBlog(long userId, Long categoryId, String title, String description, String body, List<Long> tagIds) throws Exception {
        MvcResult result = doPost("/api/blogs", blogBody(userId, categoryId, title, description, body, tagIds));
        assertEquals(201, status(result), result.getResponse().getContentAsString());
        return json(result).get("id").asLong();
    }

    private long createComment(long blogId, long userId, String body) throws Exception {
        MvcResult result = doPost("/api/blogs/" + blogId + "/comments", commentBody(userId, body));
        assertEquals(201, status(result), result.getResponse().getContentAsString());
        return json(result).get("id").asLong();
    }

    @Test
    void referenceEndpointsReturnSeededData() throws Exception {
        MvcResult statusesResult = doGet("/api/statuses");
        assertEquals(200, status(statusesResult));
        JsonNode statuses = json(statusesResult);
        assertEquals(2, statuses.size());
        assertEquals("Active", statuses.get(0).get("name").asText());
        assertEquals("Inactive", statuses.get(1).get("name").asText());

        JsonNode categories = json(doGet("/api/categories"));
        assertEquals(6, categories.size());
        assertEquals("Career & Tips", categories.get(0).get("name").asText());
        assertEquals("Programming", categories.get(1).get("name").asText());

        JsonNode tags = json(doGet("/api/tags"));
        assertEquals(6, tags.size());
        assertEquals("Git", tags.get(0).get("name").asText());
        assertEquals("JavaScript", tags.get(1).get("name").asText());

        JsonNode options = json(doGet("/api/users/options"));
        assertTrue(options.isArray());
        assertEquals(0, options.size());
    }

    @Test
    void createUserReturns201AndNormalizesEmail() throws Exception {
        MvcResult created = doPost("/api/users", userBody("  Maria Santos  ", "Maria@Example.COM", 1L));
        assertEquals(201, status(created));
        JsonNode user = json(created);
        assertTrue(user.get("id").asLong() > 0);
        assertEquals("Maria Santos", user.get("name").asText());
        assertEquals("maria@example.com", user.get("email").asText());
        assertEquals(1, user.get("status").get("id").asInt());
        assertEquals("Active", user.get("status").get("name").asText());
        assertEquals(0, user.get("blogCount").asInt());
        assertFalse(user.get("createdAt").asText().isBlank());

        long id = user.get("id").asLong();
        MvcResult fetched = doGet("/api/users/" + id);
        assertEquals(200, status(fetched));
        assertEquals("Maria Santos", json(fetched).get("name").asText());

        MvcResult noStatus = doPost("/api/users", userBody("No Status", "nostatus@example.com", null));
        assertEquals(201, status(noStatus));
        assertTrue(json(noStatus).get("status").isNull());
    }

    @Test
    void createUserValidationReturns400WithFieldMessages() throws Exception {
        MvcResult blank = doPost("/api/users", userBody("", "not-an-email", null));
        assertEquals(400, status(blank));
        JsonNode error = json(blank);
        assertEquals(400, error.get("status").asInt());
        assertEquals("Validation failed. Please check the highlighted fields.", error.get("message").asText());
        assertEquals("Name is required.", error.get("fieldErrors").get("name").asText());
        assertEquals("Email must be a valid email address.", error.get("fieldErrors").get("email").asText());
        assertEquals("/api/users", error.get("path").asText());
        assertFalse(error.get("timestamp").asText().isBlank());

        MvcResult badStatus = doPost("/api/users", userBody("A", "a@example.com", 999L));
        assertEquals(400, status(badStatus));
        assertEquals("Selected status does not exist.", json(badStatus).get("fieldErrors").get("statusId").asText());

        MvcResult longName = doPost("/api/users", userBody("x".repeat(256), "long@example.com", null));
        assertEquals(400, status(longName));
        assertEquals("Name must be at most 255 characters.", json(longName).get("fieldErrors").get("name").asText());

        MvcResult empty = doPost("/api/users", Map.of());
        assertEquals(400, status(empty));
        JsonNode emptyErrors = json(empty).get("fieldErrors");
        assertEquals("Name is required.", emptyErrors.get("name").asText());
        assertEquals("Email is required.", emptyErrors.get("email").asText());
    }

    @Test
    void duplicateEmailReturns409AndStaysReservedWhileTrashed() throws Exception {
        long userId = createUser("Maria Santos", "maria@example.com", 1L);

        MvcResult duplicate = doPost("/api/users", userBody("Other", "MARIA@example.com", 1L));
        assertEquals(409, status(duplicate));
        JsonNode error = json(duplicate);
        assertEquals("Conflict", error.get("error").asText());
        assertEquals("That email is already used.", error.get("message").asText());
        assertEquals("That email is already used.", error.get("fieldErrors").get("email").asText());

        assertEquals(204, status(doDelete("/api/users/" + userId)));
        assertEquals(409, status(doPost("/api/users", userBody("Other", "maria@example.com", 1L))));

        assertEquals(200, status(doPost("/api/trash/users/" + userId + "/restore", Map.of())));
        MvcResult ownEmail = doPut("/api/users/" + userId, userBody("Maria Santos", "MARIA@example.com", 1L));
        assertEquals(200, status(ownEmail));
        assertEquals("maria@example.com", json(ownEmail).get("email").asText());

        long otherId = createUser("Juan Dela Cruz", "juan@example.com", 1L);
        MvcResult conflict = doPut("/api/users/" + otherId, userBody("Juan Dela Cruz", "maria@example.com", 1L));
        assertEquals(409, status(conflict));
        assertEquals("That email is already used.", json(conflict).get("fieldErrors").get("email").asText());

        assertEquals(204, status(doDelete("/api/users/" + userId)));
        assertEquals(204, status(doDelete("/api/trash/users/" + userId)));
        assertEquals(201, status(doPost("/api/users", userBody("Reused", "maria@example.com", 1L))));
    }

    @Test
    void usersListSupportsSqlPaginationSearchAndStatusFilter() throws Exception {
        for (int i = 1; i <= 12; i++) {
            Long statusId = i % 2 == 0 ? 2L : 1L;
            createUser(String.format("User %02d", i), String.format("user%02d@example.com", i), statusId);
        }

        JsonNode page1 = json(doGet("/api/users?page=1"));
        assertEquals(10, page1.get("items").size());
        assertEquals(1, page1.get("currentPage").asInt());
        assertEquals(10, page1.get("pageSize").asInt());
        assertEquals(2, page1.get("totalPages").asInt());
        assertEquals(12, page1.get("totalItems").asLong());
        assertEquals("User 01", page1.get("items").get(0).get("name").asText());
        assertEquals("User 10", page1.get("items").get(9).get("name").asText());

        JsonNode page2 = json(doGet("/api/users?page=2"));
        assertEquals(2, page2.get("items").size());
        assertEquals("User 11", page2.get("items").get(0).get("name").asText());
        assertEquals("User 12", page2.get("items").get(1).get("name").asText());

        JsonNode beyond = json(doGet("/api/users?page=3"));
        assertEquals(0, beyond.get("items").size());
        assertEquals(3, beyond.get("currentPage").asInt());
        assertEquals(2, beyond.get("totalPages").asInt());
        assertEquals(12, beyond.get("totalItems").asLong());

        JsonNode search = json(doGetParams("/api/users", "q", "USER 11"));
        assertEquals(1, search.get("totalItems").asLong());
        assertEquals("User 11", search.get("items").get(0).get("name").asText());

        JsonNode emailSearch = json(doGet("/api/users?q=user05@example"));
        assertEquals(1, emailSearch.get("totalItems").asLong());
        assertEquals("User 05", emailSearch.get("items").get(0).get("name").asText());

        JsonNode inactive = json(doGet("/api/users?status_id=2"));
        assertEquals(6, inactive.get("totalItems").asLong());
        for (JsonNode item : inactive.get("items")) {
            assertEquals("Inactive", item.get("status").get("name").asText());
        }

        JsonNode combined = json(doGet("/api/users?q=user&status_id=1&page=1"));
        assertEquals(6, combined.get("totalItems").asLong());
        for (JsonNode item : combined.get("items")) {
            assertEquals("Active", item.get("status").get("name").asText());
        }

        JsonNode unknownStatus = json(doGet("/api/users?status_id=999"));
        assertEquals(0, unknownStatus.get("totalItems").asLong());
        assertEquals(0, unknownStatus.get("totalPages").asInt());

        createUser("100% Real", "hundred@example.com", 1L);
        assertEquals(1, json(doGetParams("/api/users", "q", "%")).get("totalItems").asLong());
        assertEquals(0, json(doGetParams("/api/users", "q", "_")).get("totalItems").asLong());
    }

    @Test
    void updateSoftDeleteRestoreUserFlow() throws Exception {
        long id = createUser("Maria Santos", "maria@example.com", 1L);

        MvcResult updated = doPut("/api/users/" + id, userBody("  Maria Reyes ", "maria.reyes@example.com", null));
        assertEquals(200, status(updated));
        JsonNode updatedJson = json(updated);
        assertEquals("Maria Reyes", updatedJson.get("name").asText());
        assertEquals("maria.reyes@example.com", updatedJson.get("email").asText());
        assertTrue(updatedJson.get("status").isNull());

        assertEquals(200, status(doPut("/api/users/" + id, userBody("Maria Reyes", "maria.reyes@example.com", 2L))));
        assertEquals("Inactive", json(doGet("/api/users/" + id)).get("status").get("name").asText());

        assertEquals(404, status(doPut("/api/users/999999", userBody("Ghost", "ghost@example.com", 1L))));

        assertEquals(204, status(doDelete("/api/users/" + id)));
        assertEquals(404, status(doGet("/api/users/" + id)));
        assertEquals(404, status(doDelete("/api/users/" + id)));
        assertEquals(404, status(doPut("/api/users/" + id, userBody("Maria", "maria.reyes@example.com", 1L))));

        JsonNode trashUsers = json(doGet("/api/trash/users"));
        assertEquals(1, trashUsers.size());
        assertEquals(id, trashUsers.get(0).get("id").asLong());
        assertEquals("Maria Reyes", trashUsers.get(0).get("name").asText());
        assertFalse(trashUsers.get(0).get("deletedAt").isNull());

        assertEquals(0, json(doGet("/api/users?q=maria")).get("totalItems").asLong());
        assertEquals(0, json(doGet("/api/users/options")).size());

        MvcResult restored = doPost("/api/trash/users/" + id + "/restore", Map.of());
        assertEquals(200, status(restored));
        assertEquals(id, json(restored).get("id").asLong());
        assertEquals("Inactive", json(restored).get("status").get("name").asText());

        assertEquals(404, status(doPost("/api/trash/users/" + id + "/restore", Map.of())));
        assertEquals(0, json(doGet("/api/trash/users")).size());
        assertEquals(1, json(doGet("/api/users/options")).size());
        assertEquals(404, status(doDelete("/api/trash/users/" + id)));
        assertEquals(404, status(doPost("/api/trash/users/999999/restore", Map.of())));
    }

    @Test
    void blogCreateSanitizesBodyAndHydratesTags() throws Exception {
        long authorId = createUser("Juan Dela Cruz", "juan@example.com", 1L);
        long otherAuthorId = createUser("Ana Reyes", "ana@example.com", 2L);

        String dirtyBody = "<h2>Ang hasMany</h2>"
                + "<p onclick=\"alert(1)\">Ang <strong>User</strong> ay may <em>maraming</em> Blog.</p>"
                + "<script>alert('xss')</script>"
                + "<p><a href=\"javascript:alert(1)\">bad</a> <a href=\"https://example.com\" target=\"_blank\">good</a></p>"
                + "<ul><li>One</li></ul><blockquote>Quote</blockquote>";

        MvcResult created = doPost("/api/blogs",
                blogBody(authorId, 1L, "Eloquent relationships", "Paliwanag ng hasMany.", dirtyBody, List.of(2L, 1L, 1L, 5L)));
        assertEquals(201, status(created));
        JsonNode blog = json(created);
        long blogId = blog.get("id").asLong();
        assertEquals("Eloquent relationships", blog.get("title").asText());
        assertEquals("Paliwanag ng hasMany.", blog.get("description").asText());
        assertEquals("Web Development", blog.get("category").get("name").asText());
        assertEquals(authorId, blog.get("author").get("id").asLong());
        assertEquals("Juan Dela Cruz", blog.get("author").get("name").asText());
        assertEquals(3, blog.get("tags").size());
        assertEquals("Git", blog.get("tags").get(0).get("name").asText());
        assertEquals("JavaScript", blog.get("tags").get(1).get("name").asText());
        assertEquals("PHP", blog.get("tags").get(2).get("name").asText());

        String body = blog.get("body").asText();
        assertTrue(body.contains("<h2>Ang hasMany</h2>"), body);
        assertTrue(body.contains("<strong>User</strong>"), body);
        assertTrue(body.contains("<em>maraming</em>"), body);
        assertTrue(body.contains("<blockquote>Quote</blockquote>"), body);
        assertTrue(body.contains("<ul><li>One</li></ul>"), body);
        assertTrue(body.contains("href=\"https://example.com\""), body);
        assertTrue(body.contains("rel=\"nofollow noopener noreferrer\""), body);
        assertFalse(body.contains("script"), body);
        assertFalse(body.contains("onclick"), body);
        assertFalse(body.contains("javascript:"), body);
        assertFalse(body.contains("target="), body);

        MvcResult fetched = doGet("/api/blogs/" + blogId);
        assertEquals(200, status(fetched));
        assertEquals(body, json(fetched).get("body").asText());

        assertEquals(1, json(doGet("/api/blogs?q=ELOQUENT")).get("totalItems").asLong());
        assertEquals(1, json(doGet("/api/blogs?author_id=" + authorId)).get("totalItems").asLong());
        assertEquals(1, json(doGet("/api/blogs?category_id=1")).get("totalItems").asLong());
        assertEquals(1, json(doGet("/api/blogs?tag_id=5")).get("totalItems").asLong());
        assertEquals(0, json(doGet("/api/blogs?tag_id=3")).get("totalItems").asLong());
        assertEquals(0, json(doGet("/api/blogs?q=zzz")).get("totalItems").asLong());
        assertEquals(1, json(doGet("/api/blogs?q=eloquent&author_id=" + authorId + "&category_id=1&tag_id=5")).get("totalItems").asLong());

        MvcResult emptyBody = doPost("/api/blogs", blogBody(authorId, 1L, "Empty", null, "<p><br></p>", List.of()));
        assertEquals(400, status(emptyBody));
        assertEquals("Body is required.", json(emptyBody).get("fieldErrors").get("body").asText());

        MvcResult scriptOnly = doPost("/api/blogs", blogBody(authorId, 1L, "Script only", null, "<script>alert(1)</script>", List.of()));
        assertEquals(400, status(scriptOnly));
        assertEquals("Body is required.", json(scriptOnly).get("fieldErrors").get("body").asText());

        MvcResult badAuthor = doPost("/api/blogs", blogBody(999999L, 1L, "Bad author", null, "<p>Body</p>", List.of()));
        assertEquals(400, status(badAuthor));
        assertEquals("Selected author is not available.", json(badAuthor).get("fieldErrors").get("userId").asText());

        assertEquals(204, status(doDelete("/api/users/" + otherAuthorId)));
        MvcResult trashedAuthor = doPost("/api/blogs", blogBody(otherAuthorId, 1L, "Trashed author", null, "<p>Body</p>", List.of()));
        assertEquals(400, status(trashedAuthor));
        assertEquals("Selected author is not available.", json(trashedAuthor).get("fieldErrors").get("userId").asText());

        MvcResult badCategory = doPost("/api/blogs", blogBody(authorId, 999L, "Bad category", null, "<p>Body</p>", List.of()));
        assertEquals(400, status(badCategory));
        assertEquals("Selected category does not exist.", json(badCategory).get("fieldErrors").get("categoryId").asText());

        MvcResult badTags = doPost("/api/blogs", blogBody(authorId, 1L, "Bad tags", null, "<p>Body</p>", List.of(999L)));
        assertEquals(400, status(badTags));
        assertEquals("One or more selected tags do not exist.", json(badTags).get("fieldErrors").get("tagIds").asText());

        MvcResult zeroTag = doPost("/api/blogs", blogBody(authorId, 1L, "Zero tag", null, "<p>Body</p>", List.of(0L)));
        assertEquals(400, status(zeroTag));
        assertEquals("One or more selected tags do not exist.", json(zeroTag).get("fieldErrors").get("tagIds").asText());

        MvcResult missingFields = doPost("/api/blogs", Map.of());
        assertEquals(400, status(missingFields));
        JsonNode missingErrors = json(missingFields).get("fieldErrors");
        assertEquals("Author is required.", missingErrors.get("userId").asText());
        assertEquals("Title is required.", missingErrors.get("title").asText());
        assertEquals("Body is required.", missingErrors.get("body").asText());

        MvcResult longTitle = doPost("/api/blogs", blogBody(authorId, 1L, "t".repeat(256), null, "<p>Body</p>", List.of()));
        assertEquals(400, status(longTitle));
        assertEquals("Title must be at most 255 characters.", json(longTitle).get("fieldErrors").get("title").asText());

        MvcResult updated = doPut("/api/blogs/" + blogId,
                blogBody(authorId, null, "Updated title", "", "<p>Updated <strong>body</strong></p>", List.of(3L)));
        assertEquals(200, status(updated));
        JsonNode updatedJson = json(updated);
        assertEquals("Updated title", updatedJson.get("title").asText());
        assertTrue(updatedJson.get("category").isNull());
        assertTrue(updatedJson.get("description").isNull());
        assertEquals(1, updatedJson.get("tags").size());
        assertEquals("Laravel", updatedJson.get("tags").get(0).get("name").asText());
        assertEquals("<p>Updated <strong>body</strong></p>", updatedJson.get("body").asText());

        MvcResult clearedTags = doPut("/api/blogs/" + blogId,
                blogBody(authorId, 2L, "Updated title", "Desc", "<p>Body</p>", List.of()));
        assertEquals(200, status(clearedTags));
        assertEquals(0, json(clearedTags).get("tags").size());
        assertEquals("Programming", json(clearedTags).get("category").get("name").asText());

        assertEquals(404, status(doPut("/api/blogs/999999", blogBody(authorId, 1L, "Ghost", null, "<p>Body</p>", List.of()))));
        assertEquals(404, status(doGet("/api/blogs/999999")));
    }

    @Test
    void blogListIsNewestFirstWithNinePerPageAndKeepsFilters() throws Exception {
        long authorId = createUser("Author One", "author@example.com", 1L);
        for (int i = 1; i <= 11; i++) {
            createBlog(authorId, i % 2 == 0 ? 1L : null, String.format("Blog %02d", i), "Desc " + i,
                    "<p>Body " + i + "</p>", i % 2 == 0 ? List.of(1L) : List.of());
        }

        JsonNode page1 = json(doGet("/api/blogs?page=1"));
        assertEquals(9, page1.get("items").size());
        assertEquals(1, page1.get("currentPage").asInt());
        assertEquals(9, page1.get("pageSize").asInt());
        assertEquals(2, page1.get("totalPages").asInt());
        assertEquals(11, page1.get("totalItems").asLong());
        assertEquals("Blog 11", page1.get("items").get(0).get("title").asText());
        assertEquals("Blog 03", page1.get("items").get(8).get("title").asText());

        String previous = null;
        for (JsonNode item : page1.get("items")) {
            String current = item.get("createdAt").asText();
            if (previous != null) {
                assertTrue(previous.compareTo(current) >= 0, previous + " < " + current);
            }
            previous = current;
        }

        JsonNode page2 = json(doGet("/api/blogs?page=2"));
        assertEquals(2, page2.get("items").size());
        assertEquals("Blog 02", page2.get("items").get(0).get("title").asText());
        assertEquals("Blog 01", page2.get("items").get(1).get("title").asText());

        JsonNode beyond = json(doGet("/api/blogs?page=99"));
        assertEquals(0, beyond.get("items").size());
        assertEquals(99, beyond.get("currentPage").asInt());
        assertEquals(2, beyond.get("totalPages").asInt());
        assertEquals(11, beyond.get("totalItems").asLong());

        assertEquals(5, json(doGet("/api/blogs?tag_id=1")).get("totalItems").asLong());
        assertEquals(5, json(doGet("/api/blogs?category_id=1")).get("totalItems").asLong());

        JsonNode noCategory = json(doGetParams("/api/blogs", "q", "Blog 01"));
        assertEquals(1, noCategory.get("totalItems").asLong());
        assertTrue(noCategory.get("items").get(0).get("category").isNull());

        assertEquals(400, status(doGet("/api/blogs?page=0")));
        assertEquals(400, status(doGet("/api/blogs?author_id=abc")));
        assertEquals(400, status(doGet("/api/blogs?category_id=0")));
        assertEquals(400, status(doGet("/api/blogs?tag_id=-1")));
    }

    @Test
    void commentsLifecycleValidationAndTrashedCommenter() throws Exception {
        long authorId = createUser("Author", "author@example.com", 1L);
        long commenter1 = createUser("Maria Santos", "maria@example.com", 1L);
        long commenter2 = createUser("Ana Reyes", "ana@example.com", 1L);
        long blogId = createBlog(authorId, 1L, "Blog with comments", null, "<p>Body</p>", List.of());

        MvcResult first = doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter1, "  First comment  "));
        assertEquals(201, status(first));
        JsonNode firstJson = json(first);
        long firstId = firstJson.get("id").asLong();
        assertEquals(blogId, firstJson.get("blogId").asLong());
        assertEquals(commenter1, firstJson.get("user").get("id").asLong());
        assertEquals("Maria Santos", firstJson.get("user").get("name").asText());
        assertEquals("First comment", firstJson.get("body").asText());

        long secondId = createComment(blogId, commenter2, "Second comment");

        JsonNode comments = json(doGet("/api/blogs/" + blogId + "/comments"));
        assertEquals(2, comments.size());
        assertEquals("Second comment", comments.get(0).get("body").asText());
        assertEquals("First comment", comments.get(1).get("body").asText());

        MvcResult blank = doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter1, "   "));
        assertEquals(400, status(blank));
        assertEquals("Comment is required.", json(blank).get("fieldErrors").get("body").asText());

        MvcResult tooLong = doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter1, "a".repeat(1001)));
        assertEquals(400, status(tooLong));
        assertEquals("Comment must be at most 1000 characters.", json(tooLong).get("fieldErrors").get("body").asText());

        MvcResult maxLength = doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter1, "b".repeat(1000)));
        assertEquals(201, status(maxLength));
        long maxLengthId = json(maxLength).get("id").asLong();
        assertEquals(1000, json(maxLength).get("body").asText().length());
        assertEquals(204, status(doDelete("/api/comments/" + maxLengthId)));

        MvcResult noUser = doPost("/api/blogs/" + blogId + "/comments", Map.of("body", "No user"));
        assertEquals(400, status(noUser));
        assertEquals("Commenter is required.", json(noUser).get("fieldErrors").get("userId").asText());

        MvcResult badUser = doPost("/api/blogs/" + blogId + "/comments", commentBody(999999L, "Ghost"));
        assertEquals(400, status(badUser));
        assertEquals("Selected commenter is not available.", json(badUser).get("fieldErrors").get("userId").asText());

        assertEquals(404, status(doPost("/api/blogs/999999/comments", commentBody(commenter1, "No blog"))));
        assertEquals(404, status(doGet("/api/blogs/999999/comments")));

        assertEquals(204, status(doDelete("/api/users/" + commenter2)));
        MvcResult trashedCommenter = doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter2, "Should fail"));
        assertEquals(400, status(trashedCommenter));
        assertEquals("Selected commenter is not available.", json(trashedCommenter).get("fieldErrors").get("userId").asText());

        JsonNode afterTrash = json(doGet("/api/blogs/" + blogId + "/comments"));
        assertEquals(2, afterTrash.size());
        assertEquals("Second comment", afterTrash.get(0).get("body").asText());
        assertEquals("Ana Reyes", afterTrash.get(0).get("user").get("name").asText());

        assertEquals(204, status(doDelete("/api/comments/" + firstId)));
        assertEquals(404, status(doDelete("/api/comments/" + firstId)));
        assertEquals(404, status(doDelete("/api/comments/999999")));
        assertEquals(400, status(doDelete("/api/comments/abc")));

        assertEquals(204, status(doDelete("/api/blogs/" + blogId)));
        assertEquals(404, status(doGet("/api/blogs/" + blogId + "/comments")));
        assertEquals(404, status(doPost("/api/blogs/" + blogId + "/comments", commentBody(commenter1, "Too late"))));

        assertEquals(200, status(doPost("/api/trash/blogs/" + blogId + "/restore", Map.of())));
        JsonNode restoredComments = json(doGet("/api/blogs/" + blogId + "/comments"));
        assertEquals(1, restoredComments.size());
        assertEquals(secondId, restoredComments.get(0).get("id").asLong());
    }

    @Test
    void permanentDeletesCascadeUserBlogsTagsAndComments() throws Exception {
        long userA = createUser("User A", "usera@example.com", 1L);
        long userB = createUser("User B", "userb@example.com", 1L);

        long blogA = createBlog(userA, 1L, "Blog A", null, "<p>A</p>", List.of(1L, 2L));
        long blogATrashed = createBlog(userA, 2L, "Blog A Trashed", null, "<p>AT</p>", List.of(3L));
        long blogB = createBlog(userB, 1L, "Blog B", null, "<p>B</p>", List.of(4L));

        createComment(blogA, userB, "B on A");
        createComment(blogB, userA, "A on B");
        createComment(blogB, userB, "B on B");

        assertEquals(204, status(doDelete("/api/users/" + userA)));
        JsonNode blogsAfterUserTrash = json(doGetParams("/api/blogs", "q", "Blog A"));
        assertEquals(2, blogsAfterUserTrash.get("totalItems").asLong());
        for (JsonNode item : blogsAfterUserTrash.get("items")) {
            assertEquals("User A", item.get("author").get("name").asText());
        }
        assertEquals("User A", json(doGet("/api/blogs/" + blogA)).get("author").get("name").asText());
        assertEquals(1, json(doGet("/api/users/options")).size());

        assertEquals(204, status(doDelete("/api/blogs/" + blogATrashed)));
        assertEquals(1, json(doGet("/api/trash/blogs")).size());

        assertEquals(204, status(doDelete("/api/trash/users/" + userA)));
        assertEquals(404, status(doDelete("/api/trash/users/" + userA)));
        assertEquals(0, json(doGet("/api/trash/users")).size());
        assertEquals(0, json(doGet("/api/trash/blogs")).size());

        assertEquals(404, status(doGet("/api/blogs/" + blogA)));
        assertEquals(404, status(doGet("/api/blogs/" + blogATrashed)));
        assertEquals(404, status(doDelete("/api/trash/blogs/" + blogATrashed)));
        assertEquals(200, status(doGet("/api/blogs/" + blogB)));

        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM blogs WHERE user_id = ?", Integer.class, userA));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM blog_tag WHERE blog_id IN (?, ?)", Integer.class, blogA, blogATrashed));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments WHERE blog_id IN (?, ?)", Integer.class, blogA, blogATrashed));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments WHERE user_id = ?", Integer.class, userA));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments WHERE blog_id = ?", Integer.class, blogB));

        JsonNode commentsOfB = json(doGet("/api/blogs/" + blogB + "/comments"));
        assertEquals(1, commentsOfB.size());
        assertEquals("B on B", commentsOfB.get(0).get("body").asText());

        assertEquals(201, status(doPost("/api/users", userBody("New A", "usera@example.com", 1L))));

        assertEquals(404, status(doDelete("/api/trash/blogs/" + blogB)));
        assertEquals(204, status(doDelete("/api/blogs/" + blogB)));
        assertEquals(204, status(doDelete("/api/trash/blogs/" + blogB)));
        assertEquals(404, status(doDelete("/api/trash/blogs/" + blogB)));
        assertEquals(404, status(doGet("/api/blogs/" + blogB)));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM blog_tag WHERE blog_id = ?", Integer.class, blogB));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM comments WHERE blog_id = ?", Integer.class, blogB));
    }

    @Test
    void invalidParametersUnknownRoutesAndMalformedBodiesReturnProperErrors() throws Exception {
        MvcResult badPage = doGet("/api/users?page=0");
        assertEquals(400, status(badPage));
        assertEquals("Page must be 1 or more.", json(badPage).get("fieldErrors").get("page").asText());

        MvcResult badStatusId = doGet("/api/users?status_id=abc");
        assertEquals(400, status(badStatusId));
        assertEquals("Must be a whole number.", json(badStatusId).get("fieldErrors").get("status_id").asText());

        MvcResult badPath = doGet("/api/users/abc");
        assertEquals(400, status(badPath));
        assertEquals("Must be a whole number.", json(badPath).get("fieldErrors").get("id").asText());

        MvcResult missing = doGet("/api/users/999999");
        assertEquals(404, status(missing));
        assertEquals("User not found.", json(missing).get("message").asText());
        assertEquals(404, json(missing).get("status").asInt());

        assertEquals(404, status(doGet("/api/users/0")));

        MvcResult unknown = doGet("/api/unknown");
        assertEquals(404, status(unknown));
        JsonNode unknownBody = json(unknown);
        assertEquals("Endpoint not found.", unknownBody.get("message").asText());
        assertEquals(0, unknownBody.get("fieldErrors").size());
        assertEquals("/api/unknown", unknownBody.get("path").asText());

        MvcResult wrongMethod = doPost("/api/statuses", Map.of());
        assertEquals(405, status(wrongMethod));
        assertEquals("Method not allowed.", json(wrongMethod).get("message").asText());

        MvcResult malformed = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{not-json")).andReturn();
        assertEquals(400, status(malformed));
        assertEquals("Malformed request body.", json(malformed).get("message").asText());

        MvcResult wrongType = mockMvc.perform(post("/api/users")
                .contentType(MediaType.TEXT_PLAIN)
                .content("name=x")).andReturn();
        assertEquals(415, status(wrongType));
    }

    @Test
    void sanitizerStripsDangerousMarkupAndRejectsInvisibleBodies() throws Exception {
        long authorId = createUser("Security Tester", "security@example.com", 1L);
        String dirtyBody = "<img src=x onerror=alert(1)>"
                + "<svg onload=alert(2)></svg>"
                + "<iframe src=\"https://evil.example\"></iframe>"
                + "<p style=\"color:red\" onmouseover=\"steal()\">Safe <a href=\"JaVaScRiPt:alert(1)\">bad</a> "
                + "<a href=\"data:text/html,<script>alert(1)</script>\">data</a> "
                + "<a href=\"mailto:me@example.com\">mail</a> "
                + "<a href=\"http://example.org/x\">http</a></p>"
                + "<div>Kept text</div>";

        MvcResult created = doPost("/api/blogs", blogBody(authorId, 1L, "XSS probe", "Desc", dirtyBody, List.of(1L)));
        assertEquals(201, status(created));
        String body = json(created).get("body").asText();
        assertTrue(body.contains("Safe"), body);
        assertTrue(body.contains("Kept text"), body);
        assertTrue(body.contains("href=\"mailto:me@example.com\""), body);
        assertTrue(body.contains("href=\"http://example.org/x\""), body);
        assertTrue(body.contains("rel=\"nofollow noopener noreferrer\""), body);
        assertFalse(body.contains("<img"), body);
        assertFalse(body.contains("<svg"), body);
        assertFalse(body.contains("<iframe"), body);
        assertFalse(body.contains("<div"), body);
        assertFalse(body.contains("script"), body);
        assertFalse(body.contains("onerror"), body);
        assertFalse(body.contains("onload"), body);
        assertFalse(body.contains("onmouseover"), body);
        assertFalse(body.contains("style="), body);
        assertFalse(body.toLowerCase().contains("javascript"), body);
        assertFalse(body.contains("data:"), body);

        MvcResult nbspOnly = doPost("/api/blogs", blogBody(authorId, 1L, "Blank", null, "<p>&nbsp;</p>", List.of()));
        assertEquals(400, status(nbspOnly));
        assertEquals("Body is required.", json(nbspOnly).get("fieldErrors").get("body").asText());

        MvcResult zeroWidthOnly = doPost("/api/blogs", blogBody(authorId, 1L, "Blank", null, "<p>&#8203;&#65279;</p>", List.of()));
        assertEquals(400, status(zeroWidthOnly));
        assertEquals("Body is required.", json(zeroWidthOnly).get("fieldErrors").get("body").asText());

        MvcResult withText = doPost("/api/blogs", blogBody(authorId, 1L, "Real", null, "<p>&nbsp;</p><p>Real text</p>", List.of()));
        assertEquals(201, status(withText));

        MvcResult invisibleTitle = doPost("/api/blogs", blogBody(authorId, 1L, "\u00A0\u00A0", null, "<p>Body</p>", List.of()));
        assertEquals(400, status(invisibleTitle));
        assertEquals("Title is required.", json(invisibleTitle).get("fieldErrors").get("title").asText());

        MvcResult invisibleDescription = doPost("/api/blogs", blogBody(authorId, 1L, "Title", "\u00A0", "<p>Body</p>", List.of()));
        assertEquals(201, status(invisibleDescription));
        assertTrue(json(invisibleDescription).get("description").isNull());
    }

    @Test
    void edgeCaseParametersMethodsAndTrashGuardsAreConsistent() throws Exception {
        long authorId = createUser("Edge Author", "edge@example.com", 1L);
        long blogId = createBlog(authorId, 1L, "Edge Blog", null, "<p>Body</p>", List.of(1L));

        JsonNode hugePage = json(doGet("/api/users?page=2147483647"));
        assertEquals(0, hugePage.get("items").size());
        assertEquals(2147483647L, hugePage.get("currentPage").asLong());
        assertEquals(1, hugePage.get("totalPages").asInt());
        assertEquals(1, hugePage.get("totalItems").asLong());

        assertEquals(400, status(doGetParams("/api/users", "q", "a".repeat(256))));
        assertEquals(400, status(doGet("/api/blogs?q=" + "a".repeat(256))));
        assertEquals(400, status(doGet("/api/users?status_id=0")));
        assertEquals(400, status(doGet("/api/blogs?author_id=0")));
        assertEquals(400, status(doGet("/api/blogs?page=abc")));

        MvcResult wrongMethod = mockMvc.perform(patch("/api/users/" + authorId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andReturn();
        assertEquals(405, status(wrongMethod));
        assertEquals("Method not allowed.", json(wrongMethod).get("message").asText());

        Map<String, Object> extraField = userBody("Extra Field", "extra@example.com", null);
        extraField.put("isAdmin", true);
        MvcResult ignored = doPost("/api/users", extraField);
        assertEquals(201, status(ignored));
        assertFalse(json(ignored).has("isAdmin"));

        MvcResult arrayBody = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[]")).andReturn();
        assertEquals(400, status(arrayBody));
        assertEquals("Malformed request body.", json(arrayBody).get("message").asText());

        Map<String, Object> nullTag = blogBody(authorId, 1L, "Null tag", null, "<p>Body</p>", null);
        nullTag.put("tagIds", Arrays.asList(1L, null));
        MvcResult nullTagResult = doPost("/api/blogs", nullTag);
        assertEquals(400, status(nullTagResult));
        assertEquals("One or more selected tags do not exist.", json(nullTagResult).get("fieldErrors").get("tagIds").asText());

        assertEquals(400, status(doPost("/api/blogs", blogBody(authorId, 1L, "Long desc", "d".repeat(256), "<p>Body</p>", List.of()))));
        assertEquals(400, status(doPost("/api/blogs", blogBody(authorId, 1L, "Long body", null, "<p>" + "b".repeat(200000) + "</p>", List.of()))));

        assertEquals(404, status(doDelete("/api/users/999999")));
        assertEquals(404, status(doDelete("/api/blogs/999999")));
        assertEquals(404, status(doPost("/api/trash/users/" + authorId + "/restore", Map.of())));
        assertEquals(404, status(doPost("/api/trash/blogs/" + blogId + "/restore", Map.of())));
        assertEquals(404, status(doDelete("/api/trash/users/" + authorId)));
        assertEquals(404, status(doDelete("/api/trash/blogs/" + blogId)));

        MvcResult rawComment = doPost("/api/blogs/" + blogId + "/comments", commentBody(authorId, "<b>plain</b> & <script>x</script>"));
        assertEquals(201, status(rawComment));
        assertEquals("<b>plain</b> & <script>x</script>", json(rawComment).get("body").asText());
    }
}
