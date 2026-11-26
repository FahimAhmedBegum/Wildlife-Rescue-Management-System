
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class DataLoadException(message: String, cause: Throwable) :
    Exception(message, cause)

class PersistenceManager(
    private val fileName: String = "wildlife_data.dat"
) {

    fun saveData(appData: AppData): Boolean {

        val file = File(fileName).absoluteFile

        return try {

            // Save data to a temporary file first
            val tempFile = File.createTempFile(
                "wildlife_",
                ".tmp",
                file.parentFile
            )

            try {

                FileOutputStream(tempFile).use { fileOut ->
                    ObjectOutputStream(fileOut).use { objectOut ->
                        objectOut.writeObject(appData)
                    }
                }

                // Replace the original file after a successful save
                Files.move(
                    tempFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                )

                true

            } finally {

                tempFile.delete()
            }

        } catch (e: Exception) {

            e.printStackTrace()
            false
        }
    }

    fun loadData(): AppData {

        val file = File(fileName)

        try {

            // Start with empty data if no saved file exists
            if (Files.notExists(file.toPath())) {
                return AppData()
            }

            // Load previously saved application data
            return FileInputStream(file).use { fileIn ->
                ObjectInputStream(fileIn).use { objectIn ->
                    objectIn.readObject() as AppData
                }
            }

        } catch (e: Exception) {

            throw DataLoadException(
                "Unable to load saved data from $fileName.",
                e
            )
        }
    }
}
