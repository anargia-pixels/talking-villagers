package dev.oxdeluna.talkingvillagers;

import net.minecraft.network.chat.Component;

/**
 * What a talking villager looks like this frame.
 *
 * @param ticks     since the line started
 * @param remaining until the line ends
 * @param mouth     loudness of the voice right now, 0 to 1
 */
public record SpeechState(Component text, Mood mood, float ticks, float remaining, float mouth) {
}
