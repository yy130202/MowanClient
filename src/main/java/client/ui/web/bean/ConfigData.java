package client.ui.web.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ConfigData {
    @SerializedName(value = "modules")
    public List<ModuleData> modules;
}
