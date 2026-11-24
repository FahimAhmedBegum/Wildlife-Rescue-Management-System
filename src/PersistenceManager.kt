import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class PersistenceManager(
    private val fileName: String = "wildlife_data.dat"
) {

    fun saveData(appData: AppData): Boolean {
        return try {
            val fileOut = FileOutputStream(fileName)
            val objectOut = ObjectOutputStream(fileOut)
            objectOut.writeObject(appData)
            objectOut.close()
            fileOut.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun loadData(): AppData {
        val file = File(fileName)
        if (!file.exists()) {
            return AppData()
        }

        return try {
            val fileIn = FileInputStream(file)
            val objectIn = ObjectInputStream(fileIn)
            val data = objectIn.readObject() as AppData
            objectIn.close()
            fileIn.close()
            data
        } catch (e: Exception) {
            e.printStackTrace()
            AppData()
        }
    }
}