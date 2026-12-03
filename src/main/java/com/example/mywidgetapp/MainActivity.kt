package com.example.mywidgetapp

import android.app.TimePickerDialog
import android.appwidget.AppWidgetManager
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.example.mywidgetapp.ui.theme.MyWidgetAppTheme
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

private const val AUTHOR_GITHUB_URL = "https://github.com"
private const val AUTHOR_GITHUB_USER = "fohovbb-png"

private fun tr(lang: String, key: String): String {
    return when (lang) {
        "en" -> when (key) {
            "tab_lessons" -> "Schedule"
            "tab_tests" -> "Tests"
            "tab_widget" -> "Widget"
            "tab_settings" -> "Settings"
            "from_screen" -> "Screenshot"
            "empty_day" -> "Nothing scheduled for this day"
            "add_event" -> "+ Add event"
            "upload_screen" -> "Upload screenshot"
            "training_tag" -> " • Training"
            "room_prefix" -> "room "
            "add_test_title" -> "Add test or exam"
            "subject_hint" -> "Subject (e.g. Math)"
            "type_test" -> "Test"
            "type_quiz" -> "Quiz"
            "type_exam" -> "Exam"
            "add_btn" -> "Add"
            "ok_btn" -> "OK"
            "widget_layout" -> "Widget layout"
            "style_classic" -> "Classic"
            "style_split" -> "Split (2 columns)"
            "empty_preview" -> "Add at least 1 class for preview"
            "up_next" -> "Up next:"
            "no_more_classes" -> "No more classes"
            "pin_widget" -> "Add widget to home screen"
            "color_source" -> "Widget color source"
            "src_custom" -> "Custom"
            "src_system" -> "System (Material You)"
            "src_wallpaper" -> "Wallpaper"
            "widget_bg" -> "Widget background"
            "widget_text" -> "Widget text color"
            "bg_image" -> "Background image"
            "replace_photo" -> "Replace photo"
            "choose_gallery" -> "Choose from gallery"
            "remove_photo" -> "Remove"
            "photo_blur" -> "Photo blur"
            "photo_dim" -> "Photo dim"
            "sw_progress" -> "Progress bar"
            "sw_remaining" -> "Remaining classes counter"
            "sw_next" -> "«Up next» line"
            "sw_place" -> "Show room / location"
            "sub_lang" -> "Language"
            "sub_design" -> "App Design"
            "sub_author" -> "Author"
            "choose_lang" -> "App & widget language"
            "app_theme" -> "App color theme"
            "theme_dark" -> "Dark Base"
            "theme_sys" -> "System (Material You)"
            "theme_wall" -> "Wallpaper"
            "theme_neon" -> "Blue Neon"
            "sw_app_shapes" -> "Expressive shapes in app"
            "shape_gallery" -> "Icon shape (and Material You widget)"
            "dev_title" -> "Developer & GitHub"
            "dev_desc" -> "Open-source schedule & Material You widget app"
            "open_gh" -> "Open GitHub profile"
            "replay_tour" -> "Replay welcome guide"
            "dlg_new" -> "New event"
            "dlg_edit" -> "Edit event"
            "chip_class" -> "Class"
            "chip_training" -> "Training"
            "field_title" -> "Title"
            "field_place_tr" -> "Location (e.g. Gym)"
            "field_place_cl" -> "Room (e.g. 310)"
            "btn_start" -> "Start"
            "btn_end" -> "End"
            "btn_save" -> "Save"
            "btn_cancel" -> "Cancel"
            "btn_apply" -> "Apply"
            "btn_close" -> "Close"
            "btn_add_day" -> "Add to day"
            "ocr_found" -> "Found classes"
            "ocr_none" -> "Time not found."
            "ob_welcome" -> "Welcome!"
            "ob_pick_lang" -> "Choose your language to get started"
            "ob_next" -> "Next"
            "ob_skip" -> "Skip"
            "ob_finish" -> "Get started"
            "ob_s1_t" -> "Schedule & Screenshots"
            "ob_s1_d" -> "Add classes or trainings manually, or import your entire timetable from a screenshot in one tap."
            "ob_s2_t" -> "Tests & Reminders"
            "ob_s2_d" -> "Mark upcoming tests and exams — they automatically highlight in your schedule and right on the widget."
            "ob_s3_t" -> "Material You Widget"
            "ob_s3_d" -> "Choose Classic, Split or Material You style with wavy progress bar and expressive shapes, then pin it to your home screen."
            else -> key
        }
        "fr" -> when (key) {
            "tab_lessons" -> "Cours"
            "tab_tests" -> "Contrôles"
            "tab_widget" -> "Widget"
            "tab_settings" -> "Paramètres"
            "from_screen" -> "Capture"
            "empty_day" -> "Aucun cours ce jour-là"
            "add_event" -> "+ Ajouter"
            "upload_screen" -> "Importer une capture"
            "training_tag" -> " • Sport"
            "room_prefix" -> "salle "
            "add_test_title" -> "Ajouter un contrôle"
            "subject_hint" -> "Matière (ex. Maths)"
            "type_test" -> "Contrôle"
            "type_quiz" -> "Interro"
            "type_exam" -> "Examen"
            "add_btn" -> "Ajouter"
            "ok_btn" -> "OK"
            "widget_layout" -> "Style du widget"
            "style_classic" -> "Classique"
            "style_split" -> "Divisé (2 colonnes)"
            "empty_preview" -> "Ajoutez au moins 1 cours"
            "up_next" -> "À suivre :"
            "no_more_classes" -> "Plus de cours"
            "pin_widget" -> "Ajouter à l'écran d'accueil"
            "color_source" -> "Source des couleurs"
            "src_custom" -> "Personnalisé"
            "src_system" -> "Système (Material You)"
            "src_wallpaper" -> "Fond d'écran"
            "widget_bg" -> "Arrière-plan du widget"
            "widget_text" -> "Couleur du texte"
            "bg_image" -> "Image de fond"
            "replace_photo" -> "Remplacer"
            "choose_gallery" -> "Choisir dans la galerie"
            "remove_photo" -> "Supprimer"
            "photo_blur" -> "Flou"
            "photo_dim" -> "Assombrissement"
            "sw_progress" -> "Barre de progression"
            "sw_remaining" -> "Compteur de cours restants"
            "sw_next" -> "Ligne « À suivre »"
            "sw_place" -> "Afficher la salle"
            "sub_lang" -> "Langue"
            "sub_design" -> "Design"
            "sub_author" -> "Auteur"
            "choose_lang" -> "Langue de l'application"
            "app_theme" -> "Thème de l'application"
            "theme_dark" -> "Sombre"
            "theme_sys" -> "Système (Material You)"
            "theme_wall" -> "Fond d'écran"
            "theme_neon" -> "Néon Bleu"
            "sw_app_shapes" -> "Formes expressives"
            "shape_gallery" -> "Forme des icônes (et widget)"
            "dev_title" -> "Développeur & GitHub"
            "dev_desc" -> "Application d'emploi du temps Material You"
            "open_gh" -> "Ouvrir le profil GitHub"
            "replay_tour" -> "Revoir le tutoriel"
            "dlg_new" -> "Nouvel événement"
            "dlg_edit" -> "Modifier"
            "chip_class" -> "Cours"
            "chip_training" -> "Sport"
            "field_title" -> "Titre"
            "field_place_tr" -> "Lieu (ex. Stade)"
            "field_place_cl" -> "Salle (ex. 310)"
            "btn_start" -> "Début"
            "btn_end" -> "Fin"
            "btn_save" -> "Enregistrer"
            "btn_cancel" -> "Annuler"
            "btn_apply" -> "Appliquer"
            "btn_close" -> "Fermer"
            "btn_add_day" -> "Ajouter au jour"
            "ocr_found" -> "Cours trouvés"
            "ocr_none" -> "Horaire introuvable."
            "ob_welcome" -> "Bienvenue !"
            "ob_pick_lang" -> "Choisissez votre langue pour commencer"
            "ob_next" -> "Suivant"
            "ob_skip" -> "Passer"
            "ob_finish" -> "Commencer"
            "ob_s1_t" -> "Emploi du temps & Captures"
            "ob_s1_d" -> "Ajoutez vos cours manuellement ou importez tout votre emploi du temps depuis une capture d'écran."
            "ob_s2_t" -> "Contrôles & Examens"
            "ob_s2_d" -> "Notez vos contrôles — ils s'affichent automatiquement dans vos cours et sur le widget."
            "ob_s3_t" -> "Widget Material You"
            "ob_s3_d" -> "Choisissez le style Material You avec progression ondulée et placez le widget sur votre écran."
            else -> key
        }
        "de" -> when (key) {
            "tab_lessons" -> "Plan"
            "tab_tests" -> "Arbeiten"
            "tab_widget" -> "Widget"
            "tab_settings" -> "Einstellungen"
            "from_screen" -> "Screenshot"
            "empty_day" -> "Keine Termine für diesen Tag"
            "add_event" -> "+ Hinzufügen"
            "upload_screen" -> "Screenshot laden"
            "training_tag" -> " • Training"
            "room_prefix" -> "Raum "
            "add_test_title" -> "Klassenarbeit hinzufügen"
            "subject_hint" -> "Fach (z. B. Mathe)"
            "type_test" -> "Klassenarbeit"
            "type_quiz" -> "Test"
            "type_exam" -> "Prüfung"
            "add_btn" -> "Hinzufügen"
            "ok_btn" -> "OK"
            "widget_layout" -> "Widget-Layout"
            "style_classic" -> "Klassisch"
            "style_split" -> "Geteilt (2 Spalten)"
            "empty_preview" -> "Mindestens 1 Fach hinzufügen"
            "up_next" -> "Danach:"
            "no_more_classes" -> "Keine Stunden mehr"
            "pin_widget" -> "Auf Startbildschirm platzieren"
            "color_source" -> "Farbquelle"
            "src_custom" -> "Eigene Farbe"
            "src_system" -> "System (Material You)"
            "src_wallpaper" -> "Hintergrundbild"
            "widget_bg" -> "Widget-Hintergrund"
            "widget_text" -> "Textfarbe"
            "bg_image" -> "Hintergrundbild"
            "replace_photo" -> "Ersetzen"
            "choose_gallery" -> "Aus Galerie wählen"
            "remove_photo" -> "Entfernen"
            "photo_blur" -> "Unschärfe"
            "photo_dim" -> "Abdunkeln"
            "sw_progress" -> "Fortschrittsbalken"
            "sw_remaining" -> "Verbleibende Stunden"
            "sw_next" -> "Zeile «Danach»"
            "sw_place" -> "Raum / Ort anzeigen"
            "sub_lang" -> "Sprache"
            "sub_design" -> "Design"
            "sub_author" -> "Autor"
            "choose_lang" -> "App- & Widget-Sprache"
            "app_theme" -> "App-Farbschema"
            "theme_dark" -> "Dunkel"
            "theme_sys" -> "System (Material You)"
            "theme_wall" -> "Hintergrundbild"
            "theme_neon" -> "Blaues Neon"
            "sw_app_shapes" -> "Expressive Formen in der App"
            "shape_gallery" -> "Symbolform (auch für Widget)"
            "dev_title" -> "Entwickler & GitHub"
            "dev_desc" -> "Stundenplan & Material You Widget"
            "open_gh" -> "GitHub-Profil öffnen"
            "replay_tour" -> "Einführung wiederholen"
            "dlg_new" -> "Neuer Termin"
            "dlg_edit" -> "Bearbeiten"
            "chip_class" -> "Unterricht"
            "chip_training" -> "Training"
            "field_title" -> "Titel"
            "field_place_tr" -> "Ort (z. B. Halle)"
            "field_place_cl" -> "Raum (z. B. 310)"
            "btn_start" -> "Beginn"
            "btn_end" -> "Ende"
            "btn_save" -> "Speichern"
            "btn_cancel" -> "Abbrechen"
            "btn_apply" -> "Anwenden"
            "btn_close" -> "Schließen"
            "btn_add_day" -> "Zum Tag hinzufügen"
            "ocr_found" -> "Gefundene Fächer"
            "ocr_none" -> "Keine Zeiten gefunden."
            "ob_welcome" -> "Willkommen!"
            "ob_pick_lang" -> "Wähle deine Sprache zum Starten"
            "ob_next" -> "Weiter"
            "ob_skip" -> "Überspringen"
            "ob_finish" -> "Los geht's"
            "ob_s1_t" -> "Stundenplan & Screenshots"
            "ob_s1_d" -> "Füge Fächer manuell hinzu oder importiere deinen Stundenplan per Screenshot."
            "ob_s2_t" -> "Arbeiten & Prüfungen"
            "ob_s2_d" -> "Trage Klassenarbeiten ein — sie erscheinen direkt im Plan und auf dem Widget."
            "ob_s3_t" -> "Material You Widget"
            "ob_s3_d" -> "Wähle den Material You Stil mit Wellen-Fortschritt und platziere das Widget auf dem Startbildschirm."
            else -> key
        }
        "es" -> when (key) {
            "tab_lessons" -> "Horario"
            "tab_tests" -> "Exámenes"
            "tab_widget" -> "Widget"
            "tab_settings" -> "Ajustes"
            "from_screen" -> "Captura"
            "empty_day" -> "No hay clases este día"
            "add_event" -> "+ Añadir evento"
            "upload_screen" -> "Subir captura"
            "training_tag" -> " • Entreno"
            "room_prefix" -> "aula "
            "add_test_title" -> "Añadir examen"
            "subject_hint" -> "Asignatura (ej. Álgebra)"
            "type_test" -> "Examen"
            "type_quiz" -> "Control"
            "type_exam" -> "Final"
            "add_btn" -> "Añadir"
            "ok_btn" -> "OK"
            "widget_layout" -> "Diseño del widget"
            "style_classic" -> "Clásico"
            "style_split" -> "Dividido (2 columnas)"
            "empty_preview" -> "Añade al menos 1 clase"
            "up_next" -> "Siguiente:"
            "no_more_classes" -> "No hay más clases"
            "pin_widget" -> "Añadir widget a inicio"
            "color_source" -> "Fuente de color"
            "src_custom" -> "Personalizado"
            "src_system" -> "Sistema (Material You)"
            "src_wallpaper" -> "Fondo de pantalla"
            "widget_bg" -> "Fondo del widget"
            "widget_text" -> "Color del texto"
            "bg_image" -> "Imagen de fondo"
            "replace_photo" -> "Cambiar foto"
            "choose_gallery" -> "Elegir de la galería"
            "remove_photo" -> "Quitar"
            "photo_blur" -> "Desenfoque"
            "photo_dim" -> "Oscurecer"
            "sw_progress" -> "Barra de progreso"
            "sw_remaining" -> "Contador de clases restantes"
            "sw_next" -> "Línea «Siguiente»"
            "sw_place" -> "Mostrar aula / lugar"
            "sub_lang" -> "Idioma"
            "sub_design" -> "Diseño"
            "sub_author" -> "Autor"
            "choose_lang" -> "Idioma de la app y widget"
            "app_theme" -> "Tema de color"
            "theme_dark" -> "Oscuro"
            "theme_sys" -> "Sistema (Material You)"
            "theme_wall" -> "Fondo de pantalla"
            "theme_neon" -> "Neón Azul"
            "sw_app_shapes" -> "Formas expresivas en la app"
            "shape_gallery" -> "Forma de iconos (y widget)"
            "dev_title" -> "Desarrollador y GitHub"
            "dev_desc" -> "App de horario y widget Material You"
            "open_gh" -> "Abrir perfil de GitHub"
            "replay_tour" -> "Repetir guía inicial"
            "dlg_new" -> "Nuevo evento"
            "dlg_edit" -> "Editar"
            "chip_class" -> "Clase"
            "chip_training" -> "Entreno"
            "field_title" -> "Nombre"
            "field_place_tr" -> "Lugar (ej. Gimnasio)"
            "field_place_cl" -> "Aula (ej. 310)"
            "btn_start" -> "Inicio"
            "btn_end" -> "Fin"
            "btn_save" -> "Guardar"
            "btn_cancel" -> "Cancelar"
            "btn_apply" -> "Aplicar"
            "btn_close" -> "Cerrar"
            "btn_add_day" -> "Añadir al día"
            "ocr_found" -> "Clases encontradas"
            "ocr_none" -> "No se encontró horario."
            "ob_welcome" -> "¡Bienvenido!"
            "ob_pick_lang" -> "Elige tu idioma para empezar"
            "ob_next" -> "Siguiente"
            "ob_skip" -> "Saltar"
            "ob_finish" -> "Empezar"
            "ob_s1_t" -> "Horario y Capturas"
            "ob_s1_d" -> "Añade clases o entrenamientos manualmente, o importa todo tu horario desde una captura."
            "ob_s2_t" -> "Exámenes y Avisos"
            "ob_s2_d" -> "Anota tus exámenes — aparecerán resaltados en tu horario y directamente en el widget."
            "ob_s3_t" -> "Widget Material You"
            "ob_s3_d" -> "Elige el estilo Material You con barra ondulada y añádelo a tu pantalla de inicio."
            else -> key
        }
        else -> when (key) {
            "tab_lessons" -> "Уроки"
            "tab_tests" -> "Работы"
            "tab_widget" -> "Виджет"
            "tab_settings" -> "Настройки"
            "from_screen" -> "По скрину"
            "empty_day" -> "На этот день пока пусто"
            "add_event" -> "+ Добавить событие"
            "upload_screen" -> "Загрузить скриншот"
            "training_tag" -> " • Тренировка"
            "room_prefix" -> "каб. "
            "add_test_title" -> "Добавить проверочную"
            "subject_hint" -> "Предмет (например: Алгебра)"
            "type_test" -> "Контрольная"
            "type_quiz" -> "Самостоятельная"
            "type_exam" -> "Зачёт"
            "add_btn" -> "Добавить"
            "ok_btn" -> "ОК"
            "widget_layout" -> "Макет виджета"
            "style_classic" -> "Классический"
            "style_split" -> "Сплит (2 колонки)"
            "empty_preview" -> "Добавьте хотя бы 1 урок для превью"
            "up_next" -> "Следующие:"
            "no_more_classes" -> "Уроков больше нет"
            "pin_widget" -> "Вынести виджет на рабочий стол"
            "color_source" -> "Откуда брать цвет виджета"
            "src_custom" -> "Свой цвет"
            "src_system" -> "Система (Material You)"
            "src_wallpaper" -> "Из обоев"
            "widget_bg" -> "Фон виджета"
            "widget_text" -> "Цвет текста виджета"
            "bg_image" -> "Картинка на фон виджета"
            "replace_photo" -> "Заменить фото"
            "choose_gallery" -> "Выбрать из галереи"
            "remove_photo" -> "Убрать"
            "photo_blur" -> "Размытие фото"
            "photo_dim" -> "Затемнение фото"
            "sw_progress" -> "Полоска прогресса"
            "sw_remaining" -> "Счётчик оставшихся уроков"
            "sw_next" -> "Строка «Далее»"
            "sw_place" -> "Показывать кабинет / место"
            "sub_lang" -> "Язык"
            "sub_design" -> "Дизайн"
            "sub_author" -> "Автор"
            "choose_lang" -> "Язык приложения и виджета"
            "app_theme" -> "Цветовая тема приложения"
            "theme_dark" -> "Тёмная база"
            "theme_sys" -> "Система (Material You)"
            "theme_wall" -> "Из обоев"
            "theme_neon" -> "Синий неон"
            "sw_app_shapes" -> "Фигурные формы в приложении"
            "shape_gallery" -> "Форма значков (и для виджета Material You)"
            "dev_title" -> "Разработчик и GitHub"
            "dev_desc" -> "Виджет расписания в стиле Material You"
            "open_gh" -> "Открыть профиль на GitHub"
            "replay_tour" -> "Пройти обучение заново"
            "dlg_new" -> "Новое событие"
            "dlg_edit" -> "Редактировать"
            "chip_class" -> "Урок"
            "chip_training" -> "Тренировка"
            "field_title" -> "Название"
            "field_place_tr" -> "Место (например: Старт)"
            "field_place_cl" -> "Кабинет (например: 310)"
            "btn_start" -> "Начало"
            "btn_end" -> "Конец"
            "btn_save" -> "Сохранить"
            "btn_cancel" -> "Отмена"
            "btn_apply" -> "Применить"
            "btn_close" -> "Закрыть"
            "btn_add_day" -> "Добавить в день"
            "ocr_found" -> "Найдено уроков"
            "ocr_none" -> "Время не найдено."
            "ob_welcome" -> "Добро пожаловать!"
            "ob_pick_lang" -> "Выберите язык приложения для начала"
            "ob_next" -> "Далее"
            "ob_skip" -> "Пропустить"
            "ob_finish" -> "Начать работу"
            "ob_s1_t" -> "Расписание и скриншоты"
            "ob_s1_d" -> "Добавляйте уроки и тренировки вручную или загрузите всё расписание сразу по скриншоту."
            "ob_s2_t" -> "Контрольные и заметки"
            "ob_s2_d" -> "Записывайте контрольные и самостоятельные — они автоматически появятся и в уроках, и на виджете."
            "ob_s3_t" -> "Виджет Material You"
            "ob_s3_d" -> "Выберите стиль Material You с волнистым прогрессом и фигурами, а затем вынесите виджет на рабочий стол."
            else -> key
        }
    }
}
private class MaterialExpressiveShape(
    private val preset: Int,
    private val horizontalStretch: Boolean = false
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (size.width <= 2f || size.height <= 2f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f)))
        }
        val androidPath = createMaterialShapePath(size.width, size.height, preset, horizontalStretch)
        return Outline.Generic(androidPath.asComposePath())
    }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyWidgetAppTheme(darkTheme = true) {
                AppContent()
            }
        }
    }
}
private fun jsonToLessons(arr: JSONArray) = List(arr.length()) { i ->
    val o = arr.getJSONObject(i)
    LessonItem(
        id = o.getString("id"),
        day = o.getInt("day"),
        startMin = o.getInt("startMin"),
        endMin = o.getInt("endMin"),
        title = o.getString("title"),
        place = o.optString("place", ""),
        isTraining = o.optBoolean("isTraining", false)
    )
}
private fun jsonToTests(arr: JSONArray) = List(arr.length()) { i ->
    val o = arr.getJSONObject(i)
    TestItem(
        id = o.getString("id"),
        dateStr = o.getString("dateStr"),
        subject = o.getString("subject"),
        type = o.getString("type")
    )
}
private fun lessonToObj(item: LessonItem) = JSONObject().apply {
    put("id", item.id)
    put("day", item.day)
    put("startMin", item.startMin)
    put("endMin", item.endMin)
    put("title", item.title)
    put("place", item.place)
    put("isTraining", item.isTraining)
}
private fun testToObj(item: TestItem) = JSONObject().apply {
    put("id", item.id)
    put("dateStr", item.dateStr)
    put("subject", item.subject)
    put("type", item.type)
}
@Composable
private fun rememberAppColorScheme(mode: Int): ColorScheme {
    val ctx = LocalContext.current
    val base = darkColorScheme()
    return remember(mode) {
        when (mode) {
            1 -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        val p = Color(ContextCompat.getColor(ctx, android.R.color.system_accent1_200))
                        val onP = Color(ContextCompat.getColor(ctx, android.R.color.system_accent1_900))
                        val secC = Color(ContextCompat.getColor(ctx, android.R.color.system_accent2_700))
                        val bg = Color(ContextCompat.getColor(ctx, android.R.color.system_neutral1_900))
                        base.copy(
                            primary = p,
                            onPrimary = onP,
                            secondaryContainer = secC,
                            background = bg,
                            surface = bg
                        )
                    } catch (_: Exception) {
                        base
                    }
                } else base
            }
            2 -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    try {
                        val wc = WallpaperManager.getInstance(ctx).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                        if (wc != null) {
                            val raw = wc.primaryColor.toArgb()
                            val hsl = FloatArray(3)
                            ColorUtils.colorToHSL(raw, hsl)
                            hsl[1] = hsl[1].coerceIn(0.35f, 0.80f)
                            hsl[2] = 0.72f
                            val p = Color(ColorUtils.HSLToColor(hsl))
                            hsl[2] = 0.14f
                            val bg = Color(ColorUtils.HSLToColor(hsl))
                            hsl[2] = 0.24f
                            val secC = Color(ColorUtils.HSLToColor(hsl))
                            base.copy(
                                primary = p,
                                secondaryContainer = secC,
                                background = bg,
                                surface = bg
                            )
                        } else base
                    } catch (_: Exception) {
                        base
                    }
                } else base
            }
            3 -> {
                base.copy(
                    primary = Color(0xFF60A5FA),
                    onPrimary = Color(0xFF0A192F),
                    secondaryContainer = Color(0xFF1E3A8A),
                    background = Color(0xFF090D16),
                    surface = Color(0xFF0F172A)
                )
            }
            else -> base
        }
    }
}
@Composable
private fun WavyProgressView(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    wavy: Boolean,
    modifier: Modifier = Modifier
) {
    if (!wavy) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0.05f, 1f) },
            modifier = modifier.height(5.dp).clip(RoundedCornerShape(3.dp)),
            color = activeColor,
            trackColor = trackColor
        )
        return
    }
    Canvas(modifier = modifier.height(10.dp)) {
        val cy = size.height / 2f
        val padX = 4.dp.toPx()
        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
        val p = progress.coerceIn(0.05f, 1f)
        val activeEndX = padX + usableW * p
        if (activeEndX < size.width - padX) {
            val startTrack = (activeEndX + 4.dp.toPx()).coerceAtMost(size.width - padX)
            drawLine(
                color = trackColor,
                start = Offset(startTrack, cy),
                end = Offset(size.width - padX, cy),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        val wavePath = Path()
        val amp = size.height * 0.30f
        val wavelength = 16.dp.toPx()
        var x = padX
        var first = true
        while (x <= activeEndX) {
            val y = cy + amp * sin(((x - padX) / wavelength) * 2.0 * PI).toFloat()
            if (first) {
                wavePath.moveTo(x, y)
                first = false
            } else {
                wavePath.lineTo(x, y)
            }
            x += 2f
        }
        drawPath(
            path = wavePath,
            color = activeColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
@Composable
private fun OnboardingFlow(
    cfg: WidgetConfig,
    onUpdateCfg: (WidgetConfig) -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val lang = cfg.lang
    val heroShape = MaterialExpressiveShape(preset = cfg.shapePreset, horizontalStretch = false)
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0..3) {
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (step == i) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (step == i) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
                TextButton(onClick = onFinish) {
                    Text(tr(lang, "ob_skip"))
                }
            }
            Spacer(Modifier.height(16.dp))
            if (step == 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(heroShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text("🌐", fontSize = 36.sp)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = tr(lang, "ob_welcome"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr(lang, "ob_pick_lang"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                val languages = listOf(
                    Triple("ru", "Русский", "RU"),
                    Triple("en", "English", "EN"),
                    Triple("fr", "Français", "FR"),
                    Triple("de", "Deutsch", "DE"),
                    Triple("es", "Español", "ES")
                )
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    languages.forEach { (code, titleLang, badgeCode) ->
                        val selected = cfg.lang == code
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onUpdateCfg(cfg.copy(lang = code))
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(heroShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        )
                                ) {
                                    Text(
                                        text = badgeCode,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(titleLang, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (selected) {
                                    Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                val (emoji, titleKey, descKey) = when (step) {
                    1 -> Triple("📅", "ob_s1_t", "ob_s1_d")
                    2 -> Triple("★", "ob_s2_t", "ob_s2_d")
                    else -> Triple("✦", "ob_s3_t", "ob_s3_d")
                }
                Spacer(Modifier.weight(0.6f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(heroShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(emoji, fontSize = 46.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = tr(lang, titleKey),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = tr(lang, descKey),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (step < 3) step++ else onFinish()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (step < 3) tr(lang, "ob_next") else tr(lang, "ob_finish"),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}private fun nextDateForDayOfWeek(dayOfWeek: Int): String {
    val today = LocalDate.now()
    var diff = dayOfWeek - today.dayOfWeek.value
    if (diff < 0) diff += 7
    return today.plusDays(diff.toLong()).format(DateTimeFormatter.ofPattern("dd.MM"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent() {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var settingsSubTab by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(LocalDate.now().dayOfWeek.value) }
    var lessonsJson by remember {
        mutableStateOf(
            try { ScheduleStore.loadLessonsJson(ctx) } catch (_: Exception) { JSONArray() }
        )
    }
    var testsJson by remember {
        mutableStateOf(
            try { ScheduleStore.loadTestsJson(ctx) } catch (_: Exception) { JSONArray() }
        )
    }
    var cfg by remember {
        mutableStateOf(
            try { ScheduleStore.loadConfig(ctx) } catch (_: Exception) { WidgetConfig() }
        )
    }

    val lessons = remember(lessonsJson) { jsonToLessons(lessonsJson) }
    val tests = remember(testsJson) { jsonToTests(testsJson) }
    val lang = cfg.lang

    var editingItem by remember { mutableStateOf(null as LessonItem?) }
    var showAddDialog by remember { mutableStateOf(false) }
    var ocrResultJson by remember { mutableStateOf(null as JSONArray?) }
    var ocrRawText by remember { mutableStateOf("") }
    var isOcrLoading by remember { mutableStateOf(false) }

    var colorPickerTarget by remember { mutableStateOf(null as String?) }
    var bgPreviewVersion by remember { mutableIntStateOf(0) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            isOcrLoading = true
            try {
                val rawBmp = BitmapFactory.decodeStream(ctx.contentResolver.openInputStream(uri))
                val preparedBmp = prepareBitmapForOcr(rawBmp)
                val image = InputImage.fromBitmap(preparedBmp, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        isOcrLoading = false
                        ocrRawText = visionText.text
                        ocrResultJson = parseScheduleFromVision(visionText, selectedDay)
                    }
                    .addOnFailureListener {
                        isOcrLoading = false
                    }
            } catch (_: Exception) {
                isOcrLoading = false
            }
        }
    }

    val bgImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            cfg = ScheduleStore.importBgImage(ctx, uri, cfg)
            bgPreviewVersion++
        }
    }

    val dynamicScheme = rememberAppColorScheme(cfg.appThemeMode)
    val appIconShape: Shape = if (cfg.expressiveShapes) MaterialExpressiveShape(preset = cfg.shapePreset, horizontalStretch = false) else CircleShape
    val widgetIconShape: Shape = MaterialExpressiveShape(preset = cfg.shapePreset, horizontalStretch = false)
    val widgetPillShape: Shape = MaterialExpressiveShape(preset = cfg.shapePreset, horizontalStretch = true)

    MaterialTheme(colorScheme = dynamicScheme) {
        if (!cfg.onboardingDone) {
            OnboardingFlow(
                cfg = cfg,
                onUpdateCfg = { updated ->
                    cfg = updated
                    ScheduleStore.saveConfig(ctx, updated)
                },
                onFinish = {
                    val doneCfg = cfg.copy(onboardingDone = true)
                    cfg = doneCfg
                    ScheduleStore.saveConfig(ctx, doneCfg)
                }
            )
            return@MaterialTheme
        }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            val barTitle = when (tab) {
                                0 -> tr(lang, "tab_lessons")
                                1 -> tr(lang, "tab_tests")
                                2 -> tr(lang, "tab_widget")
                                else -> tr(lang, "tab_settings")
                            }
                            Text(barTitle, fontWeight = FontWeight.Bold)
                        },
                        actions = {
                            if (tab == 0) {
                                TextButton(onClick = { imagePicker.launch("image/*") }) {
                                    Text(tr(lang, "from_screen"))
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        val navItems = listOf(
                            Triple(0, "≡", tr(lang, "tab_lessons")),
                            Triple(1, "★", tr(lang, "tab_tests")),
                            Triple(2, "◫", tr(lang, "tab_widget")),
                            Triple(3, "⚙", tr(lang, "tab_settings"))
                        )
                        navItems.forEach { (idx, symbol, label) ->
                            NavigationBarItem(
                                selected = tab == idx,
                                onClick = { tab = idx },
                                icon = {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(appIconShape)
                                            .background(
                                                if (tab == idx) MaterialTheme.colorScheme.secondaryContainer
                                                else Color.Transparent
                                            )
                                    ) {
                                        Text(symbol, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                    }
                                },
                                label = { Text(label, fontWeight = if (tab == idx) FontWeight.Bold else FontWeight.Normal) }
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (tab == 0) {
                        FloatingActionButton(
                            onClick = {
                                editingItem = null
                                showAddDialog = true
                            }
                        ) {
                            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            ) { pad ->
                Box(modifier = Modifier.padding(pad).fillMaxSize()) {
                    when (tab) {
                        0 -> {
                            val days = when (lang) {
                                "en" -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                "fr" -> listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
                                "de" -> listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
                                "es" -> listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
                                else -> listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                            }
                            val dayList = lessons.filter { it.day == selectedDay }.sortedBy { it.startMin }
                            val targetDayDateStr = nextDateForDayOfWeek(selectedDay)

                            Column(Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp, 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    days.forEachIndexed { idx, name ->
                                        FilterChip(
                                            selected = selectedDay == idx + 1,
                                            onClick = { selectedDay = idx + 1 },
                                            label = { Text(name) }
                                        )
                                    }
                                }

                                if (dayList.isEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(24.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(tr(lang, "empty_day"), style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(14.dp))
                                        Button(onClick = {
                                            editingItem = null
                                            showAddDialog = true
                                        }) { Text(tr(lang, "add_event")) }
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(onClick = { imagePicker.launch("image/*") }) {
                                            Text(tr(lang, "upload_screen"))
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(dayList, key = { it.id }) { item ->
                                            val matchedTest = if (item.isTraining) null else tests.find {
                                                it.dateStr.trim() == targetDayDateStr && subjectsMatch(item.title, it.subject)
                                            }
                                            Card(
                                                modifier = Modifier.fillMaxWidth().clickable {
                                                    editingItem = item
                                                    showAddDialog = true
                                                },
                                                shape = RoundedCornerShape(if (cfg.expressiveShapes) 20.dp else 12.dp),
                                                colors = if (matchedTest != null) CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                ) else CardDefaults.cardColors()
                                            ) {
                                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    if (cfg.expressiveShapes) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(42.dp)
                                                                .clip(appIconShape)
                                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                                                        ) {
                                                            Text(
                                                                text = if (item.isTraining) "⚡" else item.title.take(1).uppercase(),
                                                                color = MaterialTheme.colorScheme.primary,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp
                                                            )
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                    }
                                                    Column(Modifier.weight(1f)) {
                                                        val trTag = if (item.isTraining) tr(lang, "training_tag") else ""
                                                        Text(
                                                            "${fmtMin(item.startMin)} – ${fmtMin(item.endMin)}$trTag",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        if (item.place.isNotBlank()) {
                                                            val placeStr = if (item.isTraining) item.place else "${tr(lang, "room_prefix")}${item.place}"
                                                            Text(placeStr, style = MaterialTheme.typography.bodySmall)
                                                        }
                                                        if (matchedTest != null) {
                                                            Spacer(Modifier.height(6.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(MaterialTheme.colorScheme.primary)
                                                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                                                            ) {
                                                                Text(
                                                                    text = "★ ${matchedTest.type.uppercase()} • ${matchedTest.dateStr}",
                                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }
                                                    IconButton(onClick = {
                                                        val newArr = JSONArray()
                                                        lessons.filterNot { it.id == item.id }.forEach { newArr.put(lessonToObj(it)) }
                                                        lessonsJson = newArr
                                                        ScheduleStore.saveLessonsJson(ctx, newArr)
                                                    }) {
                                                        Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            val typeOptions = listOf(tr(lang, "type_test"), tr(lang, "type_quiz"), tr(lang, "type_exam"))
                            var subj by remember { mutableStateOf("") }
                            var tType by remember(lang) { mutableStateOf(typeOptions.first()) }
                            var selDate by remember { mutableStateOf(LocalDate.now()) }
                            var openDate by remember { mutableStateOf(false) }
                            Column(Modifier.fillMaxSize().padding(16.dp)) {
                                Text(tr(lang, "add_test_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = subj,
                                    onValueChange = { subj = it },
                                    label = { Text(tr(lang, "subject_hint")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(onClick = { openDate = true }) {
                                        Text(selDate.format(DateTimeFormatter.ofPattern("dd.MM")))
                                    }
                                    typeOptions.forEach { label ->
                                        FilterChip(
                                            selected = tType == label,
                                            onClick = { tType = label },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (subj.isNotBlank()) {
                                            val newItem = TestItem(
                                                id = UUID.randomUUID().toString(),
                                                dateStr = selDate.format(DateTimeFormatter.ofPattern("dd.MM")),
                                                subject = subj.trim(),
                                                type = tType
                                            )
                                            val newArr = JSONArray()
                                            tests.forEach { newArr.put(testToObj(it)) }
                                            newArr.put(testToObj(newItem))
                                            testsJson = newArr
                                            ScheduleStore.saveTestsJson(ctx, newArr)
                                            subj = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(tr(lang, "add_btn")) }
                                Spacer(Modifier.height(16.dp))
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(tests, key = { it.id }) { t ->
                                        Card(Modifier.fillMaxWidth()) {
                                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text("${t.dateStr} — ${t.subject} (${t.type})", Modifier.weight(1f))
                                                IconButton(onClick = {
                                                    val newArr = JSONArray()
                                                    tests.filterNot { it.id == t.id }.forEach { newArr.put(testToObj(it)) }
                                                    testsJson = newArr
                                                    ScheduleStore.saveTestsJson(ctx, newArr)
                                                }) {
                                                    Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (openDate) {
                                val dpState = rememberDatePickerState(
                                    initialSelectedDateMillis = selDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                                )
                                DatePickerDialog(
                                    onDismissRequest = { openDate = false },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            dpState.selectedDateMillis?.let {
                                                selDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                                            }
                                            openDate = false
                                        }) { Text(tr(lang, "ok_btn")) }
                                    }
                                ) { DatePicker(state = dpState) }
                            }
                        }
                        2 -> {
                            val pal = remember(cfg) { resolveWidgetColors(ctx, cfg) }
                            val previewData = remember(lessonsJson, testsJson, cfg) {
                                computeWidgetData(LocalDateTime.now(), lessonsJson, testsJson, cfg)
                            }
                            val bgColors = listOf(
                                0xFF343434.toInt(),
                                0xFF382725.toInt(),
                                0xFF0A1931.toInt(),
                                0xFF1E293B.toInt()
                            )
                            val fgColors = listOf(0xFFC8C8C8.toInt(), 0xFFFFFFFF.toInt(), 0xFF1A1A1A.toInt())
                            val bgPreviewBitmap = remember(cfg.hasBgImage, bgPreviewVersion) {
                                if (cfg.hasBgImage && ScheduleStore.renderedBgFile(ctx).exists()) {
                                    BitmapFactory.decodeFile(ScheduleStore.renderedBgFile(ctx).absolutePath)?.asImageBitmap()
                                } else null
                            }
                            val isMaterialYouWidget = cfg.widgetStyle == 2
                            val swatchShape: Shape = if (isMaterialYouWidget) widgetIconShape else CircleShape
                            Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(tr(lang, "widget_layout"), fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = cfg.widgetStyle == 0,
                                        onClick = {
                                            cfg = cfg.copy(widgetStyle = 0)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text(tr(lang, "style_classic")) }
                                    )
                                    FilterChip(
                                        selected = cfg.widgetStyle == 1,
                                        onClick = {
                                            cfg = cfg.copy(widgetStyle = 1)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text(tr(lang, "style_split")) }
                                    )
                                    FilterChip(
                                        selected = cfg.widgetStyle == 2,
                                        onClick = {
                                            cfg = cfg.copy(widgetStyle = 2)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text("Material You") }
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(178.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color(pal.bg))
                                ) {
                                    if (bgPreviewBitmap != null) {
                                        Image(
                                            bitmap = bgPreviewBitmap,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                        val ink = Color(pal.text)
                                        val sub = ink.copy(alpha = 0.70f)
                                        if (previewData.isEmpty) {
                                            Text(
                                                tr(lang, "empty_preview"),
                                                color = ink,
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        } else if (cfg.widgetStyle == 1) {
                                            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f).fillMaxHeight()) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(ink.copy(alpha = 0.16f))
                                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        ) {
                                                            Text(previewData.splitPill, color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        if (!previewData.badge.isNullOrBlank()) {
                                                            Spacer(Modifier.width(6.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(ink.copy(alpha = 0.24f))
                                                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                                            ) {
                                                                Text(previewData.badge.uppercase(), color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        } else if (previewData.placeText.isNotBlank()) {
                                                            Spacer(Modifier.width(8.dp))
                                                            Text(previewData.placeText, color = ink, fontSize = 12.sp)
                                                        }
                                                    }
                                                    Spacer(Modifier.height(6.dp))
                                                    Text(
                                                        previewData.title.uppercase(),
                                                        color = ink,
                                                        fontSize = 19.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val timeWithRoom = if (!previewData.badge.isNullOrBlank() && previewData.placeText.isNotBlank()) {
                                                        previewData.timeText + " • " + previewData.placeText
                                                    } else previewData.timeText
                                                    Text(timeWithRoom, color = ink, fontSize = 13.sp)
                                                    Text(previewData.splitCountdown, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    if (cfg.showProgress) {
                                                        Spacer(Modifier.height(5.dp))
                                                        WavyProgressView(
                                                            progress = previewData.splitProgress,
                                                            activeColor = ink,
                                                            trackColor = ink.copy(alpha = 0.25f),
                                                            wavy = false,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                    Spacer(Modifier.weight(1f))
                                                    HorizontalDivider(color = sub, thickness = 1.dp)
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(previewData.splitHomeText, color = ink, fontSize = 12.sp)
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Box(Modifier.width(1.5.dp).fillMaxHeight().background(ink))
                                                Spacer(Modifier.width(10.dp))
                                                Column(Modifier.width(112.dp).fillMaxHeight()) {
                                                    Text(tr(lang, "up_next"), color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(Modifier.height(5.dp))
                                                    if (previewData.splitUpcoming.length() == 0) {
                                                        Text(tr(lang, "no_more_classes"), color = sub, fontSize = 11.sp)
                                                    } else {
                                                        val shown = min(4, previewData.splitUpcoming.length())
                                                        for (k in 0 until shown) {
                                                            Text(
                                                                previewData.splitUpcoming.getString(k),
                                                                color = ink,
                                                                fontSize = 12.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Spacer(Modifier.height(3.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(Modifier.fillMaxSize()) {
                                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                    Text(previewData.header, color = sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                    previewData.badge?.let {
                                                        if (isMaterialYouWidget) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(widgetPillShape)
                                                                    .background(ink.copy(alpha = 0.22f))
                                                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(it.uppercase(), color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        } else {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(ink.copy(alpha = 0.22f))
                                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(it.uppercase(), color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (isMaterialYouWidget) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(34.dp)
                                                                .clip(widgetIconShape)
                                                                .background(ink.copy(alpha = 0.18f))
                                                        ) {
                                                            Text(
                                                                text = if (previewData.isTraining) "⚡" else previewData.title.take(1).uppercase(),
                                                                color = ink,
                                                                fontSize = 15.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        Spacer(Modifier.width(9.dp))
                                                    }
                                                    Text(previewData.title, color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(Modifier.height(2.dp))
                                                Row(Modifier.fillMaxWidth()) {
                                                    Text(previewData.timeText, color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                    Text(previewData.placeText, color = sub, fontSize = 12.sp)
                                                }
                                                Text(previewData.countdownText, color = sub, fontSize = 12.sp)
                                                Spacer(Modifier.weight(1f))
                                                Row(Modifier.fillMaxWidth()) {
                                                    Text(previewData.dayName, color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(Modifier.weight(1f))
                                                    Text(previewData.nextText, color = sub, fontSize = 11.sp)
                                                }
                                                if (cfg.showProgress) {
                                                    Spacer(Modifier.height(4.dp))
                                                    WavyProgressView(
                                                        progress = previewData.progress,
                                                        activeColor = ink,
                                                        trackColor = ink.copy(alpha = 0.25f),
                                                        wavy = isMaterialYouWidget,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        ScheduleStore.triggerWidgetUpdate(ctx)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            val mgr = AppWidgetManager.getInstance(ctx)
                                            val provider = ComponentName(ctx, ScheduleWidgetReceiver::class.java)
                                            if (mgr.isRequestPinAppWidgetSupported) {
                                                mgr.requestPinAppWidget(provider, null, null)
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(tr(lang, "pin_widget")) }
                                Text(tr(lang, "color_source"), fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = cfg.colorSource == 0,
                                        onClick = {
                                            cfg = cfg.copy(colorSource = 0)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text(tr(lang, "src_custom")) }
                                    )
                                    FilterChip(
                                        selected = cfg.colorSource == 1,
                                        onClick = {
                                            cfg = cfg.copy(colorSource = 1)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text(tr(lang, "src_system")) }
                                    )
                                    FilterChip(
                                        selected = cfg.colorSource == 2,
                                        onClick = {
                                            cfg = cfg.copy(colorSource = 2)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                        },
                                        label = { Text(tr(lang, "src_wallpaper")) }
                                    )
                                }
                                if (cfg.colorSource == 0) {
                                    Text(tr(lang, "widget_bg"), fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        bgColors.forEach { c ->
                                            Box(
                                                Modifier.size(42.dp).clip(swatchShape).background(Color(c))
                                                    .border(if (!cfg.hasBgImage && cfg.bgColor == c) 3.dp else 1.dp, Color.White, swatchShape)
                                                    .clickable {
                                                        cfg = cfg.copy(bgColor = c, hasBgImage = false)
                                                        ScheduleStore.saveConfig(ctx, cfg)
                                                    }
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(swatchShape)
                                                .background(
                                                    Brush.sweepGradient(
                                                        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                                                    )
                                                )
                                                .border(2.dp, Color.White, swatchShape)
                                                .clickable { colorPickerTarget = "bg" }
                                        ) {
                                            Text("✎", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                    Text(tr(lang, "widget_text"), fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        fgColors.forEach { c ->
                                            Box(
                                                Modifier.size(42.dp).clip(swatchShape).background(Color(c))
                                                    .border(if (cfg.textColor == c) 3.dp else 1.dp, Color.Gray, swatchShape)
                                                    .clickable {
                                                        cfg = cfg.copy(textColor = c)
                                                        ScheduleStore.saveConfig(ctx, cfg)
                                                    }
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(swatchShape)
                                                .background(
                                                    Brush.sweepGradient(
                                                        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                                                    )
                                                )
                                                .border(2.dp, Color.White, swatchShape)
                                                .clickable { colorPickerTarget = "text" }
                                        ) {
                                            Text("✎", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                    }
                                }
                                Text(tr(lang, "bg_image"), fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { bgImagePicker.launch("image/*") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (cfg.hasBgImage) tr(lang, "replace_photo") else tr(lang, "choose_gallery"))
                                    }
                                    if (cfg.hasBgImage) {
                                        OutlinedButton(onClick = {
                                            cfg = ScheduleStore.clearBgImage(ctx, cfg)
                                            bgPreviewVersion++
                                        }) {
                                            Text(tr(lang, "remove_photo"))
                                        }
                                    }
                                }
                                if (cfg.hasBgImage) {
                                    Text("${tr(lang, "photo_blur")}: ${cfg.bgBlur}", fontSize = 13.sp)
                                    Slider(
                                        value = cfg.bgBlur.toFloat(),
                                        onValueChange = { valInt -> cfg = cfg.copy(bgBlur = valInt.toInt()) },
                                        onValueChangeFinished = {
                                            ScheduleStore.rebuildBgCache(ctx, cfg)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                            bgPreviewVersion++
                                        },
                                        valueRange = 0f..25f
                                    )
                                    Text("${tr(lang, "photo_dim")}: ${(cfg.bgDim * 100).toInt()}%", fontSize = 13.sp)
                                    Slider(
                                        value = cfg.bgDim,
                                        onValueChange = { cfg = cfg.copy(bgDim = it) },
                                        onValueChangeFinished = {
                                            ScheduleStore.rebuildBgCache(ctx, cfg)
                                            ScheduleStore.saveConfig(ctx, cfg)
                                            bgPreviewVersion++
                                        },
                                        valueRange = 0f..0.85f
                                    )
                                }
                                SwitchRow(tr(lang, "sw_progress"), cfg.showProgress) {
                                    cfg = cfg.copy(showProgress = it); ScheduleStore.saveConfig(ctx, cfg)
                                }
                                if (cfg.widgetStyle != 1) {
                                    SwitchRow(tr(lang, "sw_remaining"), cfg.showRemaining) {
                                        cfg = cfg.copy(showRemaining = it); ScheduleStore.saveConfig(ctx, cfg)
                                    }
                                    SwitchRow(tr(lang, "sw_next"), cfg.showNext) {
                                        cfg = cfg.copy(showNext = it); ScheduleStore.saveConfig(ctx, cfg)
                                    }
                                }
                                SwitchRow(tr(lang, "sw_place"), cfg.showPlace) {
                                    cfg = cfg.copy(showPlace = it); ScheduleStore.saveConfig(ctx, cfg)
                                }
                            }
                        }
                        3 -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = settingsSubTab == 0,
                                        onClick = { settingsSubTab = 0 },
                                        label = { Text(tr(lang, "sub_lang")) }
                                    )
                                    FilterChip(
                                        selected = settingsSubTab == 1,
                                        onClick = { settingsSubTab = 1 },
                                        label = { Text(tr(lang, "sub_design")) }
                                    )
                                    FilterChip(
                                        selected = settingsSubTab == 2,
                                        onClick = { settingsSubTab = 2 },
                                        label = { Text(tr(lang, "sub_author")) }
                                    )
                                }
                                when (settingsSubTab) {
                                    0 -> {
                                        val languages = listOf(
                                            Triple("ru", "Русский", "RU"),
                                            Triple("en", "English", "EN"),
                                            Triple("fr", "Français", "FR"),
                                            Triple("de", "Deutsch", "DE"),
                                            Triple("es", "Español", "ES")
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(tr(lang, "choose_lang"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            languages.forEach { (code, titleLang, badgeCode) ->
                                                val selected = cfg.lang == code
                                                Card(
                                                    modifier = Modifier.fillMaxWidth().clickable {
                                                        cfg = cfg.copy(lang = code)
                                                        ScheduleStore.saveConfig(ctx, cfg)
                                                    },
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(36.dp)
                                                                .clip(appIconShape)
                                                                .background(
                                                                    if (selected) MaterialTheme.colorScheme.primary
                                                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                                                )
                                                        ) {
                                                            Text(
                                                                text = badgeCode,
                                                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                                                else MaterialTheme.colorScheme.onSurface,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp
                                                            )
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                        Text(titleLang, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                                        if (selected) {
                                                            Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    1 -> {
                                        val shapeNames = when (lang) {
                                            "en" -> listOf("Cookie 8", "Cookie 12", "Hexagon", "Clover", "Flower", "Gem", "Squircle", "Arch")
                                            "fr" -> listOf("Cookie 8", "Cookie 12", "Hexagone", "Trèfle", "Fleur", "Gemme", "Squircle", "Arche")
                                            "de" -> listOf("Keks 8", "Keks 12", "Sechseck", "Klee", "Blume", "Juwel", "Squircle", "Bogen")
                                            "es" -> listOf("Galleta 8", "Galleta 12", "Hexágono", "Trébol", "Flor", "Gema", "Squircle", "Arco")
                                            else -> listOf("Печенька 8", "Печенька 12", "6-угольник", "Клевер", "Цветок", "Самоцвет", "Суперэллипс", "Арка")
                                        }
                                        val appThemes = listOf(
                                            0 to tr(lang, "theme_dark"),
                                            1 to tr(lang, "theme_sys"),
                                            2 to tr(lang, "theme_wall"),
                                            3 to tr(lang, "theme_neon")
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Text(tr(lang, "app_theme"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                appThemes.forEach { (modeIdx, label) ->
                                                    FilterChip(
                                                        selected = cfg.appThemeMode == modeIdx,
                                                        onClick = {
                                                            cfg = cfg.copy(appThemeMode = modeIdx)
                                                            ScheduleStore.saveConfig(ctx, cfg)
                                                        },
                                                        label = { Text(label) }
                                                    )
                                                }
                                            }
                                            SwitchRow(tr(lang, "sw_app_shapes"), cfg.expressiveShapes) {
                                                cfg = cfg.copy(expressiveShapes = it)
                                                ScheduleStore.saveConfig(ctx, cfg)
                                            }
                                            Text(tr(lang, "shape_gallery"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            for (rowIdx in 0..1) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    for (colIdx in 0..3) {
                                                        val presetIdx = rowIdx * 4 + colIdx
                                                        val isSelected = cfg.shapePreset == presetIdx
                                                        val previewShape = MaterialExpressiveShape(preset = presetIdx, horizontalStretch = false)
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(
                                                                    if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                                )
                                                                .border(
                                                                    width = if (isSelected) 2.dp else 0.dp,
                                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                                    shape = RoundedCornerShape(14.dp)
                                                                )
                                                                .clickable {
                                                                    cfg = cfg.copy(shapePreset = presetIdx)
                                                                    ScheduleStore.saveConfig(ctx, cfg)
                                                                }
                                                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                                        ) {
                                                            Box(
                                                                contentAlignment = Alignment.Center,
                                                                modifier = Modifier
                                                                    .size(44.dp)
                                                                    .clip(previewShape)
                                                                    .background(
                                                                        if (isSelected) MaterialTheme.colorScheme.primary
                                                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                                    )
                                                            ) {
                                                                val numLabel = (presetIdx + 1).toString()
                                                                Text(
                                                                    text = numLabel,
                                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                    else MaterialTheme.colorScheme.onSurface,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 14.sp
                                                                )
                                                            }
                                                            Spacer(Modifier.height(6.dp))
                                                            Text(
                                                                text = shapeNames[presetIdx],
                                                                fontSize = 11.sp,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Text(tr(lang, "dev_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(20.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(52.dp)
                                                                .clip(appIconShape)
                                                                .background(MaterialTheme.colorScheme.primary)
                                                        ) {
                                                            Text(
                                                                text = "GH",
                                                                color = MaterialTheme.colorScheme.onPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 17.sp
                                                            )
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                        Column(Modifier.weight(1f)) {
                                                            Text(
                                                                text = AUTHOR_GITHUB_USER,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = AUTHOR_GITHUB_URL,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = tr(lang, "dev_desc"),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Button(
                                                        onClick = {
                                                            try {
                                                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AUTHOR_GITHUB_URL)))
                                                            } catch (_: Exception) {
                                                            }
                                                        },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(tr(lang, "open_gh"))
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            val resetCfg = cfg.copy(onboardingDone = false)
                                                            cfg = resetCfg
                                                            ScheduleStore.saveConfig(ctx, resetCfg)
                                                        },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(tr(lang, "replay_tour"))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (isOcrLoading) {
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
            colorPickerTarget?.let { target ->
                val initialInt = if (target == "bg") cfg.bgColor else cfg.textColor
                ColorPickerDialog(
                    lang = lang,
                    title = if (target == "bg") tr(lang, "widget_bg") else tr(lang, "widget_text"),
                    initialColor = initialInt,
                    onDismiss = { colorPickerTarget = null },
                    onSelect = { chosenColor ->
                        cfg = if (target == "bg") {
                            cfg.copy(bgColor = chosenColor, hasBgImage = false)
                        } else {
                            cfg.copy(textColor = chosenColor)
                        }
                        ScheduleStore.saveConfig(ctx, cfg)
                        colorPickerTarget = null
                    }
                )
            }
            if (showAddDialog) {
                LessonDialog(
                    lang = lang,
                    initial = editingItem,
                    day = selectedDay,
                    onDismiss = { showAddDialog = false },
                    onSave = { item ->
                        val newArr = JSONArray()
                        lessons.filterNot { it.id == item.id }.forEach { newArr.put(lessonToObj(it)) }
                        newArr.put(lessonToObj(item))
                        lessonsJson = newArr
                        ScheduleStore.saveLessonsJson(ctx, newArr)
                        showAddDialog = false
                    }
                )
            }
            ocrResultJson?.let { foundArr ->
                val foundItems = jsonToLessons(foundArr)
                val foundHeader = tr(lang, "ocr_found") + ": " + foundItems.size
                val noneMsg = tr(lang, "ocr_none") + "\n\n" + ocrRawText
                val roomPref = tr(lang, "room_prefix")
                AlertDialog(
                    onDismissRequest = { ocrResultJson = null },
                    title = { Text(foundHeader) },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            if (foundItems.isEmpty()) {
                                Text(noneMsg)
                            } else {
                                foundItems.forEach {
                                    val roomStr = if (it.place.isNotBlank()) " (" + roomPref + it.place + ")" else ""
                                    val rowStr = fmtMin(it.startMin) + "-" + fmtMin(it.endMin) + " • " + it.title + roomStr
                                    Text(rowStr)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        if (foundItems.isNotEmpty()) {
                            Button(onClick = {
                                val newArr = JSONArray()
                                lessons.forEach { newArr.put(lessonToObj(it)) }
                                foundItems.forEach { newArr.put(lessonToObj(it)) }
                                lessonsJson = newArr
                                ScheduleStore.saveLessonsJson(ctx, newArr)
                                ocrResultJson = null
                            }) { Text(tr(lang, "btn_add_day")) }
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { ocrResultJson = null }) { Text(tr(lang, "btn_close")) }
                    }
                )
            }
        }
    }
}
@Composable
private fun ColorPickerDialog(
    lang: String,
    title: String,
    initialColor: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    val hsvInit = remember(initialColor) {
        val arr = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor, arr)
        arr
    }
    var hue by remember { mutableFloatStateOf(hsvInit[0]) }
    var sat by remember { mutableFloatStateOf(hsvInit[1]) }
    var value by remember { mutableFloatStateOf(hsvInit[2]) }
    val currentColor = Color.hsv(hue, sat, value)
    var hexText by remember(currentColor) {
        mutableStateOf("%06X".format(0xFFFFFF and currentColor.toArgb()))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .pointerInput(hue) {
                            detectTapGestures { offset ->
                                sat = (offset.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(hue) {
                            detectDragGestures { change, _ ->
                                sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val hueColor = Color.hsv(hue, 1f, 1f)
                        drawRect(Brush.horizontalGradient(listOf(Color.White, hueColor)))
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                        val cx = sat * size.width
                        val cy = (1f - value) * size.height
                        drawCircle(Color.White, radius = 10.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(currentColor, radius = 7.dp.toPx(), center = Offset(cx, cy))
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                hue = ((offset.x / size.width) * 360f).coerceIn(0f, 360f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                hue = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rainbow = listOf(
                            Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        )
                        drawRect(Brush.horizontalGradient(rainbow))
                        val hx = (hue / 360f) * size.width
                        drawCircle(Color.White, radius = 11.dp.toPx(), center = Offset(hx, size.height / 2f))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(currentColor)
                            .border(1.dp, Color.White, RoundedCornerShape(10.dp))
                    )
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { raw ->
                            val clean = raw.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(6)
                            hexText = clean
                            if (clean.length == 6) {
                                try {
                                    val parsed = android.graphics.Color.parseColor("#" + clean)
                                    val arr = FloatArray(3)
                                    android.graphics.Color.colorToHSV(parsed, arr)
                                    hue = arr[0]; sat = arr[1]; value = arr[2]
                                } catch (_: Exception) {
                                }
                            }
                        },
                        label = { Text("HEX (#RRGGBB)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSelect(currentColor.toArgb()) }) {
                Text(tr(lang, "btn_apply"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "btn_cancel")) }
        }
    )
}
@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
@Composable
private fun LessonDialog(lang: String, initial: LessonItem?, day: Int, onDismiss: () -> Unit, onSave: (LessonItem) -> Unit) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var place by remember { mutableStateOf(initial?.place ?: "") }
    var startMin by remember { mutableIntStateOf(initial?.startMin ?: (8 * 60 + 30)) }
    var endMin by remember { mutableIntStateOf(initial?.endMin ?: (9 * 60 + 10)) }
    var isTr by remember { mutableStateOf(initial?.isTraining ?: false) }
    val startLabel = tr(lang, "btn_start") + ": " + fmtMin(startMin)
    val endLabel = tr(lang, "btn_end") + ": " + fmtMin(endMin)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) tr(lang, "dlg_new") else tr(lang, "dlg_edit")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isTr, onClick = { isTr = false }, label = { Text(tr(lang, "chip_class")) })
                    FilterChip(selected = isTr, onClick = { isTr = true }, label = { Text(tr(lang, "chip_training")) })
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr(lang, "field_title")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text(if (isTr) tr(lang, "field_place_tr") else tr(lang, "field_place_cl")) },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        TimePickerDialog(ctx, { _, h, m -> startMin = h * 60 + m }, startMin / 60, startMin % 60, true).show()
                    }, modifier = Modifier.weight(1f)) {
                        Text(startLabel)
                    }
                    OutlinedButton(onClick = {
                        TimePickerDialog(ctx, { _, h, m -> endMin = h * 60 + m }, endMin / 60, endMin % 60, true).show()
                    }, modifier = Modifier.weight(1f)) {
                        Text(endLabel)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() && endMin > startMin) {
                    onSave(
                        LessonItem(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            day = initial?.day ?: day,
                            startMin = startMin,
                            endMin = endMin,
                            title = title.trim(),
                            place = place.trim(),
                            isTraining = isTr
                        )
                    )
                }
            }) { Text(tr(lang, "btn_save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "btn_cancel")) }
        }
    )
}
private fun prepareBitmapForOcr(src: Bitmap): Bitmap {
    val sample = Bitmap.createScaledBitmap(src, 32, 32, false)
    var brightnessSum = 0L
    for (y in 0 until 32) {
        for (x in 0 until 32) {
            val p = sample.getPixel(x, y)
            brightnessSum += ((p shr 16) and 0xFF) + ((p shr 8) and 0xFF) + (p and 0xFF)
        }
    }
    val avgBrightness = brightnessSum / (32 * 32 * 3)
    if (avgBrightness >= 128) return src
    val inverted = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(inverted)
    val paint = Paint()
    val matrix = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    paint.colorFilter = ColorMatrixColorFilter(matrix)
    canvas.drawBitmap(src, 0f, 0f, paint)
    return inverted
}
private fun levenshtein(a: String, b: String): Int {
    val dp = Array(a.length + 1) { IntArray(b.length + 1) }
    for (i in 0..a.length) dp[i][0] = i
    for (j in 0..b.length) dp[0][j] = j
    for (i in 1..a.length) {
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[i][j] = min(min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost)
        }
    }
    return dp[a.length][b.length]
}
private fun matchSubjectFuzzy(raw: String): String {
    val rawLow = raw.trim().lowercase()
    if (rawLow == "m30" || rawLow == "и3о" || rawLow == "изо") return "ИЗО"
    val cleaned = raw
        .replace("bI", "ы").replace("bl", "ы").replace("BI", "ы")
        .replace("3", "з").replace("6", "б").replace("0", "о").replace("5", "б")
        .replace("Ý", "й").replace("Ä", "й").replace("Y", "ч").replace("y", "у")
        .replace("H", "н").replace("h", "н").replace("n", "п").replace("w", "ш")
        .replace("u", "и").replace("U", "и").replace("r", "г").replace("I", "л")
        .replace("p", "р").replace("P", "р").replace("c", "с").replace("C", "с")
        .replace("a", "а").replace("A", "а").replace("e", "е").replace("E", "е")
        .replace("o", "о").replace("O", "о").replace("k", "к").replace("K", "к")
        .replace("m", "м").replace("M", "м").replace("t", "т").replace("T", "т")
        .replace("x", "х").replace("X", "х").replace("b", "ь").replace("B", "в")
        .trim()
    val low = cleaned.lowercase()
    return when {
        low.contains("опзм") || low.contains("физик") || low.contains("зик") -> "Физика"
        low.contains("труа") || low.contains("труд") || low.contains("технол") -> "Труд (технология)"
        low.contains("мопог") || low.contains("биолог") -> "Биология"
        low.contains("вха") || low.contains("бжд") || low.contains("обзр") || low.contains("обж") -> "ОБЗР"
        low == "вис" || low == "виc" || low.contains("вероят") -> "ВиС"
        low.contains("англ") || low.contains("ангн") -> "Англ. яз."
        low.contains("русс") || low.contains("язык") -> "Русский язык"
        low.contains("литер") -> "Литература"
        low.contains("физк") || low.contains("зкул") -> "Физкультура"
        low.contains("алгеб") || low.contains("ангеб") -> "Алгебра"
        low.contains("геомет") -> "Геометрия"
        low.contains("истор") || low.contains("мстор") -> "История"
        low.contains("общест") -> "Обществознание"
        low.contains("информ") -> "Информатика"
        low.contains("хими") -> "Химия"
        low.contains("геогр") -> "География"
        low.contains("классн") || low.contains("кнасс") -> "Классный час"
        low.contains("разгов") || low.contains("важн") || low.contains("вакн") -> "Разговоры о важном"
        low.contains("музык") -> "Музыка"
        low.contains("изо") -> "ИЗО"
        else -> {
            val subjects = listOf(
                "Русский язык", "Литература", "Алгебра", "Геометрия", "Математика",
                "Информатика", "Физика", "Химия", "Биология", "География",
                "История", "Обществознание", "Англ. яз.", "Физкультура",
                "ВиС", "Классный час", "ОБЗР", "Труд (технология)", "Музыка", "ИЗО",
                "Разговоры о важном"
            )
            var bestSubject = cleaned
            var bestScore = Int.MAX_VALUE
            for (subj in subjects) {
                val dist = levenshtein(low, subj.lowercase())
                val maxAllowed = (subj.length * 0.5).toInt().coerceAtLeast(2)
                if (dist <= maxAllowed && dist < bestScore) {
                    bestScore = dist
                    bestSubject = subj
                }
            }
            bestSubject.replaceFirstChar { it.uppercase() }
        }
    }
}
private fun extractTimeRange(text: String): IntArray? {
    val nums = JSONArray()
    var i = 0
    while (i < text.length) {
        if (text[i].isDigit()) {
            var j = i
            while (j < text.length && text[j].isDigit()) j++
            val part = text.substring(i, j)
            if (part.length == 4) {
                nums.put(part.substring(0, 2).toInt())
                nums.put(part.substring(2, 4).toInt())
            } else if (part.length <= 2) {
                nums.put(part.toInt())
            }
            i = j
        } else {
            i++
        }
    }
    if (nums.length() >= 4) {
        val sh = nums.getInt(0)
        val sm = nums.getInt(1)
        val eh = nums.getInt(2)
        val em = nums.getInt(3)
        if (sh in 6..22 && eh in 6..23 && sm in 0..59 && em in 0..59) {
            val start = sh * 60 + sm
            val end = eh * 60 + em
            if (end > start && (end - start) <= 180) {
                return intArrayOf(start, end)
            }
        }
    }
    return null
}
private fun isRoomNumber(text: String): Boolean {
    val t = text.trim()
    if (t.length !in 2..4) return false
    return t.take(2).all { it.isDigit() } && t.dropLast(1).all { it.isDigit() }
}
private fun parseScheduleFromVision(visionText: Text, day: Int): JSONArray {
    val ignoreWords = listOf("лента", "расписание", "задания", "оценки", "сегодня", "5g", "pacn", "cerog", "lehta")
    val allLines = visionText.textBlocks
        .flatMap { it.lines }
        .filter { it.boundingBox != null && it.boundingBox!!.top > 110 }
        .sortedBy { it.boundingBox!!.top }
    val result = JSONArray()
    for (i in allLines.indices) {
        val lineObj = allLines[i]
        val text = lineObj.text.trim()
        val times = extractTimeRange(text) ?: continue
        val timeBox = lineObj.boundingBox!!
        val timeTop = timeBox.top
        val timeLeft = timeBox.left
        var rawTitle = ""
        for (back in 1..8) {
            val prev = allLines.getOrNull(i - back) ?: break
            val pBox = prev.boundingBox!!
            val dy = timeTop - pBox.top
            if (dy > 360) break
            val dx = abs(pBox.left - timeLeft)
            val pText = prev.text.trim()
            if (dx < 260 &&
                pText.length >= 3 &&
                extractTimeRange(pText) == null &&
                !isRoomNumber(pText) &&
                ignoreWords.none { pText.lowercase().contains(it) }
            ) {
                rawTitle = matchSubjectFuzzy(pText)
                break
            }
        }
        var place = ""
        for (near in -2..2) {
            if (near == 0) continue
            val cand = allLines.getOrNull(i + near) ?: continue
            val cBox = cand.boundingBox!!
            val dy = abs(cBox.top - timeTop)
            val cText = cand.text.trim()
            if (dy < 65 && cBox.left > timeLeft && isRoomNumber(cText)) {
                place = cText
                break
            }
        }
        if (rawTitle.isBlank()) {
            val nextNum = result.length() + 1
            rawTitle = when (place) {
                "459" -> "Русский язык"
                "101", "134", "461" -> "Англ. яз."
                else -> "Урок " + nextNum
            }
        }
        result.put(JSONObject().apply {
            put("id", UUID.randomUUID().toString())
            put("day", day)
            put("startMin", times[0])
            put("endMin", times[1])
            put("title", rawTitle.take(40))
            put("place", place)
            put("isTraining", rawTitle.contains("трен", ignoreCase = true))
        })
    }
    return result
}