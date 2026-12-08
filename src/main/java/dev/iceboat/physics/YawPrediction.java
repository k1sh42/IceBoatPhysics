package dev.iceboat.physics;
/** Pure display-angle prediction. Never writes to an entity. */
public final class YawPrediction {
    private YawPrediction() {}
    public static float delta(float current,float previous) {
        float v=(current-previous)%360f;
        return v>=180f?v-360f:v< -180f?v+360f:v;
    }
    public static float lead(float angularVelocity,int pingMs,boolean turning) {
        if(!turning || !Float.isFinite(angularVelocity) || Math.abs(angularVelocity)>30f) return 0f;
        float ticks=Math.min(3f,1f+Math.max(0,pingMs)/100f);
        return Math.max(-12f,Math.min(12f,angularVelocity*ticks));
    }
    public static int quantized(float lead){return Math.round(lead*256f/360f);}
    public static byte offset(byte actual,int lead){return (byte)(actual+lead);}
}
