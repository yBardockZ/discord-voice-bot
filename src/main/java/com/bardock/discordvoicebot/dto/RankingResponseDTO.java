package com.bardock.discordvoicebot.dto;

import com.bardock.discordvoicebot.entity.GuildStats;
import io.swagger.v3.oas.annotations.media.Schema;

public record RankingResponseDTO(
        @Schema(description = "Discord user ID", example = "987654321098765432")
        Long userId,

        @Schema(description = "Discord username", example = "bardock")
        String username,

        @Schema(description = "URL of the user's Discord avatar", example = "https://cdn.discordapp.com/avatars/987654321098765432/abc123.png")
        String avatarUrl,

        @Schema(description = "Total voice time on the guild, in seconds", example = "154320")
        Long totalSeconds,

        @Schema(description = "Total voice time formatted as a human-readable string", example = "42h 52m")
        String formattedTime
) {
    public static RankingResponseDTO fromEntity(GuildStats guildStats, String formattedTime) {
        return new RankingResponseDTO(
                guildStats.getUser().getId(),
                guildStats.getUser().getUsername(),
                guildStats.getUser().getUserPicture(),
                guildStats.getTotalTime(),
                formattedTime
        );
    }
}
