package org.polyfrost.chattweaks.config

import net.minecraft.client.Minecraft
import net.minecraft.client.OptionInstance
import net.minecraft.client.Options
//? if = 1.8.9
//import org.polyfrost.chattweaks.compat.OptionsCompat
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import java.util.concurrent.atomic.AtomicBoolean

object VanillaChatOptions {
    private const val CATEGORY = "chattweaks.config.category.general"
    private const val BEHAVIOR = "chattweaks.config.subcategory.behavior"

    private val saveQueued = AtomicBoolean()

    @Volatile
    private var broadcastQueued = false

    fun attach(tree: Tree) {
        //~ if =1.8.9 'Options::' -> 'OptionsCompat::' {
        tree.put(
            dropdown(
                "vanilla_chat_visibility",
                "chattweaks.config.vanilla.chat-visibility",
                "chattweaks.config.vanilla.chat-visibility.description",
                arrayOf("chattweaks.config.vanilla.chat-visibility.option.shown", "chattweaks.config.vanilla.chat-visibility.option.commands-only", "chattweaks.config.vanilla.chat-visibility.option.hidden"),
                Options::chatVisibility,
            ),
        )

        tree.put(toggle("vanilla_chat_colors", "chattweaks.config.vanilla.chat-colors", "chattweaks.config.vanilla.chat-colors.description", Options::chatColors, true))
        tree.put(toggle("vanilla_chat_links", "chattweaks.config.vanilla.chat-links", "chattweaks.config.vanilla.chat-links.description", Options::chatLinks))
        tree.put(toggle("vanilla_chat_links_prompt", "chattweaks.config.vanilla.chat-links-prompt", "chattweaks.config.vanilla.chat-links-prompt.description", Options::chatLinksPrompt))
        //~}
        //? if > 1.8.9 {
        tree.put(toggle("vanilla_auto_suggestions", "chattweaks.config.vanilla.auto-suggestions", "chattweaks.config.vanilla.auto-suggestions.description", Options::autoSuggestions))
        tree.put(
            toggle(
                "vanilla_hide_matched_names",
                "chattweaks.config.vanilla.hide-matched-names",
                "chattweaks.config.vanilla.hide-matched-names.description",
                Options::hideMatchedNames,
            ),
        )
        tree.put(
            toggle(
                "vanilla_only_show_secure_chat",
                "chattweaks.config.vanilla.only-show-secure-chat",
                "chattweaks.config.vanilla.only-show-secure-chat.description",
                Options::onlyShowSecureChat,
            ),
        )
        //? if >=1.21.10
        tree.put(toggle("vanilla_save_chat_drafts", "chattweaks.config.vanilla.save-chat-drafts", "chattweaks.config.vanilla.save-chat-drafts.description", Options::saveChatDrafts))

        tree.put(chatDelay())
        //?}
    }

    private fun toggle(
        id: String,
        title: String,
        description: String,
        accessor: (Options) -> OptionInstance<Boolean>,
        broadcast: Boolean = false,
    ): Property<Boolean> {
        val property = Properties.functional(
            { options()?.let { accessor(it).get() } ?: false },
            { value: Boolean? ->
                val options = options()
                if (options != null && value != null) {
                    accessor(options).set(value)
                    flush(broadcast)
                }
            },
            id,
            title,
            description,
            Boolean::class.javaObjectType,
        )
        return decorate(property, Visualizer.SwitchVisualizer::class.java, title, description)
    }

    //? if > 1.8.9 {
    private fun chatDelay(): Property<Float> {
        val title = "chattweaks.config.vanilla.chat-delay"
        val description = "chattweaks.config.vanilla.chat-delay.description"
        val property = Properties.functional(
            { options()?.chatDelay()?.get()?.toFloat() ?: 0f },
            { value: Float? ->
                val options = options()
                if (options != null && value != null) {
                    options.chatDelay().set(value.toDouble())
                    flush(false)
                }
            },
            "vanilla_chat_delay",
            title,
            description,
            Float::class.javaObjectType,
        )
        decorate(property, Visualizer.SliderVisualizer::class.java, title, description)
        property.addMetadata("min", 0f)
        property.addMetadata("max", 6f)
        property.addMetadata("step", 0.1f)
        return property
    }
    //?}

    private fun <E : Enum<E>> dropdown(
        id: String,
        title: String,
        description: String,
        labels: Array<String>,
        accessor: (Options) -> OptionInstance<E>,
    ): Property<Int> {
        val property = Properties.functional(
            { options()?.let { accessor(it).get() }?.let { it.declaringJavaClass.enumConstants.indexOf(it) } ?: 0 },
            { index: Int? ->
                val instance = options()?.let(accessor)
                val constant = if (index == null) null else instance?.get()?.declaringJavaClass?.enumConstants?.getOrNull(index)
                if (constant != null) {
                    instance?.set(constant)
                    flush(true)
                }
            },
            id,
            title,
            description,
            Int::class.javaObjectType,
        )
        decorate(property, Visualizer.DropdownVisualizer::class.java, title, description)
        property.addMetadata("options", labels)
        return property
    }

    private fun <T> decorate(property: Property<T>, visualizer: Class<out Visualizer>, title: String, description: String): Property<T> {
        property.addMetadata("visualizer", visualizer)
        property.addMetadata("title", title)
        property.addMetadata("description", description)
        property.addMetadata("category", CATEGORY)
        property.addMetadata("subcategory", BEHAVIOR)
        return property
    }

    private fun options(): Options? = Minecraft.getInstance().options

    private fun flush(broadcast: Boolean) {
        if (broadcast) broadcastQueued = true
        val minecraft = Minecraft.getInstance()
        if (!saveQueued.compareAndSet(false, true)) return
        minecraft.execute {
            saveQueued.set(false)
            minecraft.options.save()
            if (broadcastQueued) {
                broadcastQueued = false
                minecraft.options.broadcastOptions()
            }
        }
    }
}
