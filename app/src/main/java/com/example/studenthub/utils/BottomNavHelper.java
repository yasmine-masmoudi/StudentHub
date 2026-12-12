
package com.example.studenthub.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.example.studenthub.R;
import com.example.studenthub.activities.HomeActivity;
import com.example.studenthub.activities.ProfileActivity;
import com.example.studenthub.activities.SubjectsActivity;
import com.example.studenthub.activities.TasksActivity;

public class BottomNavHelper {

    public static void setup(Activity activity, int selectedId) {

        int[] ids = {
                R.id.navHome,
                R.id.navSubjects,
                R.id.navTasks,
                R.id.navProfile
        };

        Class<?>[] destinations = {
                HomeActivity.class,
                SubjectsActivity.class,
                TasksActivity.class,
                ProfileActivity.class
        };

        for (int i = 0; i < ids.length; i++) {
            final Class<?> destination = destinations[i];
            TextView item = activity.findViewById(ids[i]);

            if (item == null) continue;

            item.setTextColor(activity.getColor(
                    ids[i] == selectedId ? R.color.teal : R.color.text_gray));

            item.setOnClickListener(v -> {
                if (activity.getClass() == destination) return;

                Intent intent = new Intent(activity, destination);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
            });
        }
    }
}
