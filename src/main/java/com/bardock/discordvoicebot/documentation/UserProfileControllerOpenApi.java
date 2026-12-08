package com.bardock.discordvoicebot.documentation;

import com.bardock.discordvoicebot.dto.UserProfileResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@Tag(name = "User Profile", description = "Endpoints to search individual statistics")
public interface UserProfileControllerOpenApi {

    @Operation(
            summary = "Search for voice times",
            description = "Returns the total time the user spent in calls on a specific server."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User profile retrieved successfully, containing the total voice time on the given guild.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserProfileResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid 'userId' or 'guildId' path parameter (e.g. a non-numeric value).",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "InvalidPathParameter",
                                    value = """
                                            {
                                              "type": "about:blank",
                                              "title": "Invalid parameter in the URL",
                                              "status": 400,
                                              "detail": "the parameter 'userId' received an invalid value. Make sure you send an java.lang.Long.",
                                              "instance": "/api/v1/users/abc/guilds/123456789012345678/profile",
                                              "timestamp": "2026-12-08T17:32:10.123456Z"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No voice activity recorded for the given user on the given guild.",
                    content = @Content(
                            mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "UserNotFound",
                                    value = """
                                            {
                                              "type": "about:blank",
                                              "title": "Resource not found",
                                              "status": 404,
                                              "detail": "User ID: 987654321098765432 have no hours logged on the server: 123456789012345678.",
                                              "instance": "/api/v1/users/987654321098765432/guilds/123456789012345678/profile",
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
                                              "instance": "/api/v1/users/987654321098765432/guilds/123456789012345678/profile",
                                              "timestamp": "2026-12-08T17:32:10.123456Z"
                                            }
                                            """
                            )
                    )
            )
    })
    ResponseEntity<UserProfileResponseDTO> getUserProfile(
            @Parameter(description = "Discord user ID", example = "987654321098765432", required = true)
            Long userId,
            @Parameter(description = "Discord guild (server) ID", example = "123456789012345678", required = true)
            Long guildId);

}
