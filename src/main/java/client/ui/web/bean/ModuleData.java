package client.ui.web.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModuleData {
    @SerializedName(value = "name")
    public String name;

    @SerializedName(value = "enable")
    public boolean enable;

    @SerializedName(value = "keyCode")
    public int keyCode;

    @SerializedName(value = "keyName")
    public String keyName;

    @SerializedName(value = "values")
    public List<ValueData> values;
}
