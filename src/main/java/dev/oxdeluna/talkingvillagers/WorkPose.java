package dev.oxdeluna.talkingvillagers;

/**
 * A working villager's arms this frame.
 *
 * @param weight 0 to 1 while the arms unfold, which also grows the items into the hands
 */
public record WorkPose(Job job, float weight, Job.Arms arms) {
}
