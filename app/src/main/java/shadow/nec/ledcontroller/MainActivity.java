package shadow.nec.ledcontroller;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private LEDController controller;
    private boolean isPowerOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        controller = new LEDController(this);
        Map<Integer, Integer> commandMap = LedCommands.getCommandMap();

        // Color and brightness buttons
        for (Integer buttonId : commandMap.keySet()) {
            findViewById(buttonId).setOnClickListener(view -> {
                Integer command = commandMap.get(view.getId());
                if (command != null) {
                    Signal signal = new Signal(LedCommands.ADDRESS, command, false, true);
                    controller.transmit(signal);
                }
            });
        }

        // Power button toggle logic
        Button btnPower = findViewById(R.id.btn_power);
        btnPower.setOnClickListener(v -> {
            int command = isPowerOn ? LedCommands.POWER_OFF : LedCommands.POWER_ON;
            isPowerOn = !isPowerOn;

            Signal signal = new Signal(LedCommands.ADDRESS, command, false, true);
            controller.transmit(signal);
        });
    }
    public void onRemoteClick(View view) {
        if (controller.necFrequencySupported()) {
            String hexTag = view.getTag().toString();
            int command = Integer.parseInt(hexTag, 16);

            Signal signal = new Signal(LedCommands.ADDRESS, command, false, true);
            controller.transmit(signal);
        }
    }
}