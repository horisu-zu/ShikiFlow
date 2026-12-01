package com.example.shikiflow.utils

import com.example.shikiflow.domain.model.comment.EntityData
import com.example.shikiflow.domain.model.comment.EntityType

object LinkRouter {
    private val anilistLinkRegex = Regex(
        pattern = """https?://anilist\.co/(anime|manga|character|staff|user|activity)/([0-9]+)(?:/([A-Za-z0-9][A-Za-z0-9-]*))?/?"""
    )
    private val shikimoriLinkRegex = Regex(
        """^(?:https?://shikimori\.[a-z]+)?/(animes|mangas|ranobe|characters|people|comments)/[a-z]?(\d+)\S*$"""
    )

    fun getEntityData(url: String): EntityData? {
        val (segment, id) = anilistLinkRegex.matchEntire(url)?.destructured
            ?: shikimoriLinkRegex.matchEntire(url)?.destructured
            ?: return null

        val type = when (segment) {
            "anime", "animes" -> EntityType.Anime
            "manga", "mangas" -> EntityType.Manga
            "ranobe" -> EntityType.Ranobe
            "character", "characters" -> EntityType.Character
            "staff", "people" -> EntityType.Staff
            "comments" -> EntityType.CommentReply
            else -> return null
        }

        return EntityData(id = id, type = type)
    }
}