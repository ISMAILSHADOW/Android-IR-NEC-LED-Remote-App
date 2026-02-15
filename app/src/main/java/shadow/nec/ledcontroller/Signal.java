package shadow.nec.ledcontroller;

import android.util.Log;

import java.util.ArrayList;

public class Signal {
    private ArrayList<Integer> pattern = new ArrayList<>();
    public static final int NEC_HEADER_MARK = 9000;
    public static final int NEC_HEADER_SPACE = 4500;
    public static final int NEC_REPEAT_SPACE = 2250;
    public static final int NEC_BIT_MARK = 560;
    public static final int NEC_ONE_SPACE = 1690;
    public static final int NEC_ZERO_SPACE = 560;
    public static final int REPEAT_INTERVAL_MS = 110;


    public Signal(int address, int command, boolean isRepeat, boolean extended) {
        address &= 0xFFFF;
        command &= 0xFF;

        if (isRepeat) {
            addMark(NEC_HEADER_MARK);
            addSpace(NEC_REPEAT_SPACE);
            addMark(NEC_BIT_MARK);
            return;
        }

        int addInverse = ~address;
        int commandInverse = ~command;

        addHeader();

        if (extended) {
            addInt(address, 16);
        } else {
            addInt(address, 8);
            addInt(addInverse, 8);
        }

        addInt(command, 8);
        addInt(commandInverse, 8);
        addFooter();
    }

    public int[] getPattern() {
        int[] patternList = new int[pattern.size()];
        for (int i = 0;i < pattern.size();i++) {
            patternList[i] = pattern.get(i);
        }
        return patternList;
    }

    private void addHeader() {
        addMark(NEC_HEADER_MARK);
        addSpace(NEC_HEADER_SPACE);
    }

    private void addFooter() {
        addMark(NEC_BIT_MARK);
    }

    private void addInt(int integer, int size) {
        for (int i = 0;i < size;i++){
            int bit = (integer >> i) & 1;
            if (bit == 1) addOneBit();
            else addZeroBit();
        }
    }

    private void addOneBit() {
        addMark(NEC_BIT_MARK);
        addSpace(NEC_ONE_SPACE);
    }

    private void addZeroBit() {
        addMark(NEC_BIT_MARK);
        addSpace(NEC_ZERO_SPACE);
    }
    private void addMark(int duration){
        if (pattern.size() % 2 == 0) {
            pattern.add(duration);
        } else {
            Log.i("DEBUG", "[X] Error: Trying to add a mark where a space is expected!");
        }
    }

    private void addSpace(int duration) {
        if (pattern.size() % 2 == 1) {
            pattern.add(duration);
        } else {
            Log.i("DEBUG", "[X] Error: Trying to add a mark where a space is expected!");
        }
    }
}
