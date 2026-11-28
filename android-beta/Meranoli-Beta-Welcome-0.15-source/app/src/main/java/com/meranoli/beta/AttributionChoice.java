package com.meranoli.beta;

/** Private Beta onboarding preview only. Does not save or transmit answers. */
public final class AttributionChoice {
    private static final String[] OPTIONS={"Instagram","Facebook","X","Reddit","TikTok","YouTube","Google","ChatGPT","Claude","Gemini","A friend or family member","Other","I don’t remember"};
    private AttributionChoice(){}
    public static int count(){return OPTIONS.length;}
    public static String label(int index){if(!isValid(index))throw new IllegalArgumentException("invalid choice");return OPTIONS[index];}
    public static boolean isValid(int index){return index>=0&&index<OPTIONS.length;}
}
