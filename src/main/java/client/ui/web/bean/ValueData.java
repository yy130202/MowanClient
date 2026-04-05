package client.ui.web.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ValueData {
    @SerializedName(value = "name")
    public String name;

    @SerializedName(value = "type")
    public String type;

    @SerializedName(value = "enable")
    public boolean enable;

    @SerializedName(value = "numberValue")
    public float numberValue;

    @SerializedName(value = "min")
    public float min;

    @SerializedName(value = "max")
    public float max;

    @SerializedName(value = "currentMode")
    public String currentMode;

    @SerializedName(value = "modes")
    public List<String> modes;
}
