package client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

import java.lang.reflect.Field;

public class AltManager {

    public static void login() {
        try {
            User user = Minecraft.getInstance().getUser();
            Field name = User.class.getDeclaredField("name");
            name.setAccessible(true);
            name.set(user, "CocoaT_T");
            Field uuid = User.class.getDeclaredField("uuid");
            uuid.setAccessible(true);
            uuid.set(user, "0c39d223fdf54413b2cf5835a89db8ae");
            Field accessToken = User.class.getDeclaredField("accessToken");
            accessToken.setAccessible(true);
            accessToken.set(user, "eyJraWQiOiIwNDkxODEiLCJhbGciOiJSUzI1NiJ9.eyJ4dWlkIjoiMjUzNTQ2Njg1NTgyOTkyNCIsImFnZyI6IkFkdWx0Iiwic3ViIjoiMWEyN2QwNmYtZjU1MC00NDQ1LWFmNTUtNTM3YWZhZDhkNzAyIiwiYXV0aCI6IlhCT1giLCJucyI6ImRlZmF1bHQiLCJyb2xlcyI6W10sImlzcyI6ImF1dGhlbnRpY2F0aW9uIiwiZmxhZ3MiOlsib3JkZXJzXzIwMjIiLCJtc2FtaWdyYXRpb25fc3RhZ2U0IiwidHdvZmFjdG9yYXV0aCIsIm11bHRpcGxheWVyIl0sInByb2ZpbGVzIjp7Im1jIjoiMGMzOWQyMjMtZmRmNS00NDEzLWIyY2YtNTgzNWE4OWRiOGFlIn0sInBsYXRmb3JtIjoiUENfTEFVTkNIRVIiLCJwZmQiOlt7InR5cGUiOiJtYyIsImlkIjoiMGMzOWQyMjMtZmRmNS00NDEzLWIyY2YtNTgzNWE4OWRiOGFlIiwibmFtZSI6IkNvY29hVF9UIn1dLCJuYmYiOjE3NjEwNTUwOTQsImV4cCI6MTc2MTE0MTQ5NCwiaWF0IjoxNzYxMDU1MDk0LCJhaWQiOiJmZTcyZWRjMi0zYTZmLTQyODAtOTBlOC1lMmJlYjY0Y2U3ZTEifQ.JlpcHab3Tu49xOFgRWkaZLhWe8MIKnWQsmOhMzCHU2j6jq8qDES-IWtxo_iyWy_wnrT9kMQSZBY1r1WN4eJDOhR4Z0HyL_t-epYtp-CabG_dyWqiMZRAtHI1e7WwcWM94EKy55QCPZq7W5NgsDbvco9qOvFm8WHsuBKt9EEixrpHU9FrH0oqTz8kGctPYYQWjsITkioMugBo4w9Z5eeeOhGTvJfNXIFyuTKOj6pChkFfg8Y1KEF0n4Q-MAfVIM6N9pERNAZ9C2-cx4NYVs9WwPrHoQC6HmtpatMSb52K6zYj79sDR90_FRlB1z7ul7asMh-4onhlQeyRnJBEvbhzeA");
        } catch (Exception e) {
        }
    }
}
