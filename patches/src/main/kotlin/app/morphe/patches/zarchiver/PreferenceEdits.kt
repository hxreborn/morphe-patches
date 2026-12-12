package app.morphe.patches.zarchiver

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.util.asSequence
import org.w3c.dom.Element

internal fun editPreferences(
    fileName: String,
    tags: List<String>,
    key: String,
    edit: (Element) -> Unit,
) {
    val edited = decode("res/xml*/$fileName").sumOf { path ->
        document(path).use { document ->
            tags.asSequence()
                .flatMap { document.getElementsByTagName(it).asSequence() }
                .filterIsInstance<Element>()
                .filter { it.getAttribute("android:key") == key }
                .onEach(edit)
                .count()
        }
    }
    if (edited == 0) throw PatchException("No ${tags.joinToString("/")} with android:key $key in res/xml*/$fileName")
}
