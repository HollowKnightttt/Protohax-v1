import org.cloudburstmc.nbt.NBTInputStream
import org.cloudburstmc.nbt.NBTOutputStream
import org.cloudburstmc.nbt.NbtMap
import org.cloudburstmc.nbt.NbtType
import org.cloudburstmc.nbt.NbtUtils
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

fun main() {
    // 1. Build an NbtMap (Compound Tag)
    val itemTag: NbtMap = NbtMap.builder()
        .putString("Name", "minecraft:diamond_sword")
        .putInt("Count", 1)
        .putByte("Unbreakable", 1.toByte())
        .putCompound("tag", NbtMap.builder()
            .putInt("Damage", 0)
            .putList("Enchantments", NbtType.COMPOUND, listOf(
                NbtMap.builder()
                    .putShort("id", 9.toShort()) // Sharpness
                    .putShort("lvl", 5.toShort())
                    .build()
            ))
            .build()
        )
        .build()

    // 2. Serialize to Bytes (Bedrock Network / VarInt format)
    val outputStream = ByteArrayOutputStream()
    NbtUtils.createNetworkWriter(outputStream).use { writer: NBTOutputStream ->
        writer.writeTag(itemTag)
    }
    val rawBytes: ByteArray = outputStream.toByteArray()

    // 3. Deserialize from Bytes
    val inputStream = ByteArrayInputStream(rawBytes)
    val readTag: NbtMap = NbtUtils.createNetworkReader(inputStream).use { reader: NBTInputStream ->
        reader.readTag() as NbtMap
    }

    // 4. Access Data Safely
    val itemName = readTag.getString("Name")
    val nestedTag = readTag.getCompound("tag")
    val enchantments = nestedTag.getList("Enchantments", NbtType.COMPOUND)
    val firstEnchantLevel = enchantments.firstOrNull()?.getShort("lvl") ?: 0

    println("Item: $itemName | Sharpness Level: $firstEnchantLevel")
}
