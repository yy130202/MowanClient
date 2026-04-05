package client.ui.web.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CategoryData {
    @SerializedName(value = "name")
    public String name;

    @SerializedName(value = "modules")
    public List<ModuleData> modules;
}
