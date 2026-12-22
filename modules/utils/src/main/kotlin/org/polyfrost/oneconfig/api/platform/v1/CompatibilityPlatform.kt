package org.polyfrost.oneconfig.api.platform.v1

import net.kyori.adventure.text.Component

@JvmDefaultWithoutCompatibility
public interface CompatibilityPlatform {
    public fun displayChatMessage(text: Component)
    public fun displayChatMessage(text: String) {
        displayChatMessage(Component.text(text))
    }
    public val mods: Set<ModInfo>
    public val isDevelopment: Boolean
    public fun version(): String
    public fun loader(): String
    public fun options(): Options
    public fun keys(): Keys

    public fun windowHandle(): Long

    public fun fps(): Int

    public fun resolveComponent(component: Component): String
    public fun wrapPlatformComponent(component: Any): Any
}
