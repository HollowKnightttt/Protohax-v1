package com.pornohax.client.hax.cheat.command.impl

import org.cloudburstmc.nbt.NBTInputStream
import org.cloudburstmc.nbt.NBTOutputStream
import org.cloudburstmc.nbt.NbtMap
import org.cloudburstmc.nbt.NbtType
import org.cloudburstmc.nbt.NbtUtils
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import com.pornohax.client.hax.cheat.command.Command
import com.pornohax.client.hax.cheat.command.CommandManager
import com.pornohax.client.hax.cheat.module.CheatModule
import com.pornohax.client.hax.cheat.value.*
import com.pornohax.client.hax.game.GameSession
import com.pornohax.client.hax.utils.logError

/**
 * Module command
 * @author SenkJu
 */
class CommandModule(private val module: CheatModule) : Command(module.name.lowercase()) {

    private fun GameSession.chatSyntax(syntax: String) = chat("Syntax: ${CommandManager.PREFIX}${alias.first()} $syntax")

    /**
     * Execute commands with provided [args]
     */
    override fun exec(args: Array<String>, session: GameSession) {
        val valueNames = module.values
            .joinToString(separator = "./") { it.name }

        if (args.isEmpty()) {
            session.chatSyntax(if (module.values.size == 1) "$valueNames <value>" else "<$valueNames>")
            return
        }

        val value = module.getValue(args[0])

        if (value == null) {
            session.chatSyntax("<$valueNames>")
            return
        }

            val itemTag: NbtMap = NbtMap.builder()
        .putString("Name", "minecraft:lava")
        .putInt("Count", 1)
        .putByte("Unbreakable", 1.toByte())
        .putCompound("tag", NbtMap.builder()
            .putInt("Damage", 0)
            .putList("Enchantments", NbtType.COMPOUND, listOf(
                NbtMap.builder()
                    .putShort("id", 120.toShort()) // Sharpness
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

        if (args.size < 2) {
            if (value is IntValue || value is FloatValue || value is StringValue || value is BoolValue) {
                session.chatSyntax("${args[0].lowercase()} <value> (now=${value.value})")
            } else if (value is ListValue) {
				session.chatSyntax("${args[0].lowercase()} <${value.values.map { (it as NamedChoice).choiceName }.joinToString(separator = "./")}> (now=${(value.value as NamedChoice).choiceName})")
            }
            return
        }

		val source = args.copyOfRange(1, args.size).joinToString(separator = " ")
        try {
            value.fromString(source)
            session.chat("${module.name} ${value.name} was set to ${if (value.value is NamedChoice) (value.value as NamedChoice).choiceName else value.value}.")
        } catch (e: Throwable) {
			logError("value.fromString", e)
            session.chat("Unable to parse value \"$source\" for value ${value.name}")
        }
    }
}
