package com.bardock.discordvoicebot.documentation;

import com.bardock.discordvoicebot.dto.RankingResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@Tag(name = "Guild Statistics", description = "Endpoints for retrieving voice channel statistics from Discord guilds")
public interface GuildStatsControllerOpenApi {

    @Operation(
            summary = "Get guild voice ranking",
            description = "Retrieves a paginated ranking of users with the highest voice channel activity inside a specific guild, ordered by total time descending."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Ranking page retrieved successfully. Returns an empty page when the guild has no recorded voice activity.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RankingResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "RankingPage",
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "userId": 987654321098765432,
                                                  "username": "bardock",
                                                  "avatarUrl": "https://cdn.discordapp.com/avatars/987654321098765432/abc123.png",
                                                  "totalSeconds": 154320,
                                                  "formattedTime": "42h 52m"
                                                },
                                                {
                                                  "userId": 123456789012345678,
                                                  "username": "vegeta",
                                                  "avatarUrl": "https://cdn.discordapp.com/avatars/123456789012345678/def456.png",
                                                  "totalSeconds": 98040,
                                                  "formattedTime": "27h 14m"
                                                }
                                              ],
                                              "pageable": {
                                                "pageNumber": 0,
                                                "pageSize": 10,
                                                "sort": { "sorted": false, "empty": true, "unsorted": true },
                                                "offset": 0,
                                                "paged": true,
                                                "unpaged": false
                                              },
                                              "last": true,
                                              "totalElements": 2,
                                              "totalPages": 1,
                                              "size": 10,
                                              "number": 0,
                                              "sort": { "sorted": false, "empty": true, "unsorted": true },
                                              "first": true,
                                              "numberOfElements": 2,
                                              "empty": false
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid 'guildId' path parameter (e.g. a non-numeric value).",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "InvalidGuildId",
                                    value = """
                                            {
                                              "type": "about:blank",
                                              "title": "Invalid parameter in the URL",
                                              "status": 400,
                                              "detail": "the parameter 'guildId' received an invalid value. Make sure you send an java.lang.Long.",
                                              "instance": "/api/v1/guilds/abc/ranking",
                                              "timestamp": "2026-12-08T17:32:10.123456Z"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error.",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "InternalServerError",
                                    value = """
                                            {
                                              "type": "about:blank",
                                              "title": "Internal server error",
                                              "status": 500,
                                              "detail": "An unexpected internal error has occurred.",
                                              "instance": "/api/v1/guilds/123456789012345678/ranking",
                                              "timestamp": "2026-12-08T17:32:10.123456Z"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<Page<RankingResponseDTO>> getGuildRanking(
            @Parameter(description = "Discord guild (server) ID", example = "123456789012345678", required = true)
            Long guildId,
            @ParameterObject Pageable pageable);

}
