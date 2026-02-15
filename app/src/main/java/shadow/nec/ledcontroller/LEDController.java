package shadow.nec.ledcontroller;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.ConsumerIrManager;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.sql.Array;
import java.util.ArrayList;

public class LEDController {
    private static final int NEC_FREQUENCY = 38000;
    private static ConsumerIrManager irManager = null;
    private static boolean isRunning = false;


    public LEDController(Context context) {
        boolean supportsIr = context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CONSUMER_IR);

        if (supportsIr){
            android.util.Log.i("DEBUG", "[+] IR Supported!");
            irManager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
        }else{
            android.util.Log.i("DEBUG", "[X] IR Not Supported!");
        }
    }

    public boolean necFrequencySupported() {
        if (irManager == null)
            return false;

        ConsumerIrManager.CarrierFrequencyRange[] ranges = irManager.getCarrierFrequencies();

        for (ConsumerIrManager.CarrierFrequencyRange range : ranges) {
            if (range.getMaxFrequency() >= 38000 && range.getMinFrequency() <= 38000){
                return true;
            }
            android.util.Log.i("DEBUG", "Range: " + range.getMinFrequency() + " - " + range.getMaxFrequency());
        }

        return false;
    }

    public void transmit(Signal signal) {
        irManager.transmit(NEC_FREQUENCY, signal.getPattern());
    }

    // The function i used to find out which address the led strip controller used.
    // It's not being used now but i am leaving it for reference.
    public void bruteforceCommands(TextView statusText) {
        if (isRunning) return;
        isRunning = true;
        Handler mainHandler = new Handler(Looper.getMainLooper());

        int[] standardAddresses = {0x00, 0xF7, 0x04, 0xEF};
        int[] extendedAddresses = {0xEF00, 0x00FF};

        new Thread(() -> {
            try {
                for (int address : standardAddresses) {
                    for (int command = 0; command <= 0xFF; command++) {
                        if (!isRunning) return;
                        updateUI(mainHandler, statusText, address, command, false);

                        Signal signal = new Signal(address, command, false, false);
                        transmit(signal);
                        Thread.sleep(150);
                    }
                }

                for (int address : extendedAddresses) {
                    for (int command = 0; command <= 0xFF; command++) {
                        if (!isRunning) return;
                        updateUI(mainHandler, statusText, address, command, true);

                        Signal signal = new Signal(address, command, false, true);
                        transmit(signal);
                        Thread.sleep(150);
                    }
                }

                mainHandler.post(() -> statusText.setText("Brute-force complete."));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                isRunning = false;
            }
        }).start();
    }

    private void updateUI(Handler handler, TextView statusText, int address, int command, boolean isExtended) {
        final String type = isExtended ? "Ext" : "Std";
        final String currentTest = String.format("Test %s | Addr: 0x%04X | Cmd: 0x%02X", type, address, command);
        handler.post(() -> statusText.setText(currentTest));
    }
}
