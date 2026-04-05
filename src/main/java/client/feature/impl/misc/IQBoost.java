package client.feature.impl.misc;

import client.feature.Category;
import client.feature.Module;
import client.value.impl.NumberValue;

public class IQBoost extends Module {
    public static NumberValue iq = new NumberValue("智商", 0, 0, 114514);

    public IQBoost() {
        name = "IQBoost";
        category = Category.Misc;
        addValues(iq);
    }
}