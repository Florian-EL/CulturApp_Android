package com.example.culturapp_android.data

class LibraryRepository(
    private val filmDao: FilmDao,
    private val serieDao: SerieDao,
    private val romanDao: RomanDao,
    private val mangaDao: MangaDao,
    private val webtoonDao: WebtoonDao,
    private val wattpadDao: WattpadDao,
    private val citationDao: CitationDao,
) {

    suspend fun getFilm(): List<Film> = filmDao.getFilm()
    suspend fun getSerie(): List<Serie> = serieDao.getSerie()
    suspend fun getRoman(): List<Roman> = romanDao.getRoman()
    suspend fun getManga(): List<Manga> = mangaDao.getManga()
    suspend fun getWebtoon(): List<Webtoon> = webtoonDao.getWebtoon()
    suspend fun getWattpad(): List<Wattpad> = wattpadDao.getWattpad()
    suspend fun getCitation(): List<Citation> = citationDao.getCitation()

    suspend fun saveFilm(film: Film): Long {
        val existingFilm =
            if (film.id != null) filmDao.getFilm().find { it.id == film.id } else null
        val oldTitrePrincipal = existingFilm?.titre_principal

        val calculated = MediaCalculator.calculateFilm(film)
        val savedId = filmDao.insertFilm(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newVo = calculated.vo,
            updateVo = true,
            excludeFilmId = film.id ?: savedId.toInt()
        )
        return savedId
    }

    suspend fun saveSerie(serie: Serie): Long {
        val existingSerie =
            if (serie.id != null) serieDao.getSerie().find { it.id == serie.id } else null
        val oldTitrePrincipal = existingSerie?.titre_principal

        val calculated = MediaCalculator.calculateSerie(serie)
        val savedId = serieDao.insertSerie(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newVo = calculated.vo,
            newStudio = calculated.studio,
            updateVo = true,
            excludeSerieId = serie.id ?: savedId.toInt()
        )
        return savedId
    }

    suspend fun saveRoman(roman: Roman): Long {
        val existingRoman =
            if (roman.id != null) romanDao.getRoman().find { it.id == roman.id } else null
        val oldTitrePrincipal = existingRoman?.titre_principal

        val calculated = MediaCalculator.calculateRoman(roman)
        val savedId = romanDao.insertRoman(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newAuteur = calculated.auteur,
            newVo = null,
            updateVo = false,
            excludeRomanId = roman.id ?: savedId.toInt()
        )
        return savedId
    }

    suspend fun saveManga(manga: Manga): Long {
        val existingManga =
            if (manga.id != null) mangaDao.getManga().find { it.id == manga.id } else null
        val oldTitrePrincipal = existingManga?.titre_principal

        val calculated = MediaCalculator.calculateManga(manga)
        val savedId = mangaDao.insertManga(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newAuteur = calculated.auteur,
            newVo = calculated.vo,
            updateVo = true,
            excludeMangaId = manga.id ?: savedId.toInt()
        )
        return savedId
    }

    suspend fun saveWebtoon(webtoon: Webtoon): Long {
        val existingWebtoon =
            if (webtoon.id != null) webtoonDao.getWebtoon().find { it.id == webtoon.id } else null
        val oldTitrePrincipal = existingWebtoon?.titre_principal

        val calculated = MediaCalculator.calculateWebtoon(webtoon)
        val savedId = webtoonDao.insertWebtoon(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newAuteur = calculated.auteur,
            newVo = null,
            updateVo = false,
            excludeWebtoonId = webtoon.id ?: savedId.toInt()
        )
        return savedId
    }

    suspend fun saveWattpad(wattpad: Wattpad): Long {
        val existingWattpad =
            if (wattpad.id != null) wattpadDao.getWattpad().find { it.id == wattpad.id } else null
        val oldTitrePrincipal = existingWattpad?.titre_principal

        val calculated = MediaCalculator.calculateWattpad(wattpad)
        val savedId = wattpadDao.insertWattpad(calculated)

        syncMatchingWorks(
            oldTitrePrincipal = oldTitrePrincipal,
            newTitrePrincipal = calculated.titre_principal,
            newType = calculated.type,
            newGenre = calculated.genre,
            newAuteur = calculated.auteur,
            newVo = null,
            updateVo = false,
            excludeWattpadId = wattpad.id ?: savedId.toInt()
        )
        return savedId
    }

    private suspend fun syncMatchingWorks(
        oldTitrePrincipal: String?,
        newTitrePrincipal: String?,
        newType: String?,
        newGenre: String?,
        newVo: String?,
        newStudio: String? = null,
        newAuteur: String? = null,
        updateVo: Boolean,
        excludeFilmId: Int? = null,
        excludeSerieId: Int? = null,
        excludeMangaId: Int? = null,
        excludeRomanId: Int? = null,
        excludeWebtoonId: Int? = null,
        excludeWattpadId: Int? = null
    ) {
        val targetTitle = oldTitrePrincipal?.trim()?.takeIf { it.isNotEmpty() }
            ?: newTitrePrincipal?.trim()?.takeIf { it.isNotEmpty() }
        if (targetTitle.isNullOrEmpty()) return

        // Film
        val films = filmDao.getFilm()
        for (f in films) {
            if (f.id != null && f.id == excludeFilmId) continue
            if (f.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedF = f.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    vo = if (updateVo) newVo else f.vo
                )
                filmDao.insertFilm(MediaCalculator.calculateFilm(updatedF))
            }
        }

        // Serie
        val series = serieDao.getSerie()
        for (s in series) {
            if (s.id != null && s.id == excludeSerieId) continue
            if (s.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedS = s.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    vo = if (updateVo) newVo else s.vo,
                    studio = newStudio ?: s.studio
                )
                serieDao.insertSerie(MediaCalculator.calculateSerie(updatedS))
            }
        }

        // Manga
        val mangas = mangaDao.getManga()
        for (m in mangas) {
            if (m.id != null && m.id == excludeMangaId) continue
            if (m.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedM = m.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    vo = if (updateVo) newVo else m.vo,
                    auteur = newAuteur ?: m.auteur
                )
                mangaDao.insertManga(MediaCalculator.calculateManga(updatedM))
            }
        }

        // Roman
        val romans = romanDao.getRoman()
        for (r in romans) {
            if (r.id != null && r.id == excludeRomanId) continue
            if (r.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedR = r.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    auteur = newAuteur ?: r.auteur
                )
                romanDao.insertRoman(MediaCalculator.calculateRoman(updatedR))
            }
        }

        // Webtoon
        val webtoons = webtoonDao.getWebtoon()
        for (w in webtoons) {
            if (w.id != null && w.id == excludeWebtoonId) continue
            if (w.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedW = w.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    auteur = newAuteur ?: w.auteur
                )
                webtoonDao.insertWebtoon(MediaCalculator.calculateWebtoon(updatedW))
            }
        }

        // Wattpad
        val wattpads = wattpadDao.getWattpad()
        for (wt in wattpads) {
            if (wt.id != null && wt.id == excludeWattpadId) continue
            if (wt.titre_principal?.trim().equals(targetTitle, ignoreCase = true)) {
                val updatedWt = wt.copy(
                    titre_principal = newTitrePrincipal,
                    type = newType,
                    genre = newGenre,
                    auteur = newAuteur ?: wt.auteur
                )
                wattpadDao.insertWattpad(MediaCalculator.calculateWattpad(updatedWt))
            }
        }
    }

    suspend fun saveCitation(citation: Citation): Long {
        return citationDao.insertCitation(citation)
    }

    suspend fun deleteFilm(film: Film) = filmDao.deleteFilm(film)
    suspend fun deleteSerie(serie: Serie) = serieDao.deleteSerie(serie)
    suspend fun deleteRoman(roman: Roman) = romanDao.deleteRoman(roman)
    suspend fun deleteManga(manga: Manga) = mangaDao.deleteManga(manga)
    suspend fun deleteWebtoon(webtoon: Webtoon) = webtoonDao.deleteWebtoon(webtoon)
    suspend fun deleteWattpad(wattpad: Wattpad) = wattpadDao.deleteWattpad(wattpad)
    suspend fun deleteCitation(citation: Citation) = citationDao.deleteCitation(citation)
}
