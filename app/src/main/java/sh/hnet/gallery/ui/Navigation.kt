package sh.hnet.gallery.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import sh.hnet.gallery.R

/** Navigation bar destinations (SPEC §3.1); each keeps its own back stack. Settings open over a tab from its top bar. The app's icons are filled (the owner, 1 Dec 2026; decisions-m3 item 8), an unselected destination keeps the outlined one as M3's bar draws it. */
enum class Tab(val root: Screen, @param:StringRes val label: Int, @param:DrawableRes val icon: Int, @param:DrawableRes val selectedIcon: Int) {
    PHOTOS(Screen.Photos, R.string.label_nav_photos, R.drawable.ic_photo_library_outlined, R.drawable.ic_photo_library),
    ALBUMS(Screen.Albums, R.string.label_nav_albums, R.drawable.ic_photo_album_outlined, R.drawable.ic_photo_album),
    SEARCH(Screen.Search, R.string.label_nav_search, R.drawable.ic_search_outlined, R.drawable.ic_search),
}

@Serializable
sealed interface Screen : NavKey {
    @Serializable data object Photos : Screen
    @Serializable data object Albums : Screen
    @Serializable data object Search : Screen
    /** A collection of the Albums tab, by [sh.hnet.gallery.model.CollectionKind] name. */
    @Serializable data class Collection(val kind: String) : Screen
    @Serializable data object Trash : Screen
    @Serializable data object Vault : Screen

    /** Places (SPEC §13.1) and its pages; a country's or town's index is valid for the place data of [version] only. */
    @Serializable data object Places : Screen
    @Serializable data class PlaceCountry(val country: Int, val version: Int) : Screen
    @Serializable data class PlaceTown(val settlement: Int, val version: Int) : Screen
    @Serializable data object NoLocation : Screen

    /** The map (SPEC §13.3): around every located item, or at a point (Info's small map). */
    @Serializable data class Map(val lat: Double? = null, val lon: Double? = null) : Screen
    /** A source's album (SPEC-albums §9.10), by [sh.hnet.gallery.model.FolderKey.key]. */
    @Serializable data class Folder(val key: String) : Screen
    /** A user album (SPEC-albums §9.7), by its id. */
    @Serializable data class Album(val id: Long) : Screen

    /** The picker adding to a user album (SPEC-albums §9.6, §9.9; LOGIKA §16.6). */
    @Serializable data class PickForAlbum(val id: Long) : Screen
    @Serializable data object Settings : Screen
    @Serializable data object SettingsPhotos : Screen
    @Serializable data object SettingsViewer : Screen
    @Serializable data object SettingsSharing : Screen
    @Serializable data object SettingsSlideshow : Screen
    @Serializable data object SettingsVault : Screen
    @Serializable data object SettingsPlaces : Screen
    @Serializable data object SettingsBackup : Screen
    @Serializable data object SettingsAbout : Screen
    @Serializable data object SettingsLicenses : Screen
    @Serializable data object SettingsPlaceData : Screen
    @Serializable data object SettingsLanguage : Screen
    @Serializable data object SettingsReset : Screen
    @Serializable data object SettingsWhatsNew : Screen
    @Serializable data object SettingsLicense : Screen
}
