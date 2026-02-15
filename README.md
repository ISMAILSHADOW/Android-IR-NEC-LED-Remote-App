# What Is This?
A POC I made to control a generic cheap LED strip from my android using it's IR blaster.

Someone gave me that LED strip but they lost the remote that controls it :)

So I saw the IR receiver dangling from the LED's controller and thought if this is IR, and my phone has an IR blaster, does android allow me to control it? What is the signal it expects? How does IR work?

So this project is the final very simple remote app i made to explore IR and control the LEDs in my room.

I am publishing this in a repo so it can be a learning resource or reference for anyone wanting to explore this topic.
It contains a very simple implementation of the Extended NEC protocol which is the standard for a lot of IR devices.

<video width="100%" controls>
  <source src="assets/video.mp4" type="video/mp4">
  Your browser does not support the video tag.
</video>

And below i am documenting the process i took to reverse engineer the protocol.

# The Process
To control an IR device like that we need to figure out two things:

1. First, What protocol does the LED controller use or expect?

2. Second, Does android allow us to control the IR blaster enough to implement the protocol correctly? (Since we want to make an android app)

### 1. The Protocol
A quick research tells us that most LED strips like that (And most IR devices) use the [NEC protocol](https://www.sbprojects.net/knowledge/ir/nec.php).

NEC is pretty simple. You can read the article I linked above for details.

But what you need to know is that it requires the IR blaster to use a 38khz carrier frequency because the receiver on the LED strip has a band-pass filter to ignore sunlight and room lights. It only "sees" infrared light that flickers at exactly 38,000 Hz

And it sends two notable pieces of data encoded in a certain way:
1. The address. which is a way to differentiate between IR devices. You could say an ID.
2. The command. Usually the address is constant when talking to the same device and the command is what changes.

Both are 8 bit integers. (In Extended NEC the address is 16 bits though)

So does android allow us to send 38khz IR signals?
### 2. The Android Hardware API
Android has a class called [`ConsumerIrManager`](https://developer.android.com/reference/android/hardware/ConsumerIrManager?hl=en). Which has a "transmit" function that allows you to control both the carrier frequency and the exact on/off pattern in microseconds. Perfect! 

![Android Docs](assets/transmit_function.png)


### 3. Implementation
Since i don't have the remote, there is no way to know the address for that specific controller without bruteforcing.

Since Extended NEC has a 16 bit address bruteforcing 65536 addresses x 256 commands is going to take hours.

So i asked an LLM for the most popular addreses used for these types of devices and bruteforced that after implementing the Extended NEC protocol from scratch in Signal.java

Here's the bruteforce code:
```java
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
```

After finding the correct address which turned out to be `0xEF00` in my case.

I started trying all 256 possible commands and was able to map what each command does to it's code

```java
public static final int ADDRESS = 0xEF00;

public static final int BRIGHT_UP = 0x00;
public static final int BRIGHT_DOWN = 0x01;
public static final int POWER_OFF = 0x02;
public static final int POWER_ON = 0x03;

// Some of the codes are not here because i don't care about them in my app.
public static final int RED = 0x04;
public static final int GREEN = 0x05;
public static final int BLUE = 0x06;
public static final int WHITE = 0x07;
public static final int ORANGE = 0x08;
public static final int PURPLE = 0x0A;
public static final int YELLOW = 0x0C;
public static final int CYAN = 0x0D;
public static final int PINK = 0x0E;
```

And that's it. I don't think anyone will read this, but i hope someone will find it useful.