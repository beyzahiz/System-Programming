public class Simulator {
    private int[] memory;
    private int[] registers;
    private int flags;
    private boolean running;

    // Register indeksleri
    public static final int A = 0; // Akümülatör A
    public static final int B = 1; // Akümülatör B
    public static final int X = 2; // İndeks register
    public static final int PC = 3; // Program Counter
    public static final int SP = 4; // Stack Pointer

    // Flag bitleri
    public static final int CARRY = 0x01;
    public static final int OVERFLOW = 0x02;
    public static final int ZERO = 0x04;
    public static final int NEGATIVE = 0x08;
    public static final int HALF_CARRY = 0x10;
    public static final int INTERRUPT = 0x20;

    public Simulator() {
        memory = new int[65536]; // 64K bellek
        registers = new int[5]; // 5 register
        flags = 0;
        running = false;

        // Başlangıç değerleri
        registers[SP] = 0xFF; // Stack pointer başlangıç değeri
    }

    public void loadProgram(int[] program, int startAddress) {
        // Programı belleğe yükle
        for (int i = 0; i < program.length; i++) {
            memory[startAddress + i] = program[i];
        }
        registers[PC] = startAddress;
    }

    public void step() {
        if (!running)
            return;

        int opcode = memory[registers[PC]++];
        executeInstruction(opcode);
    }

    public void run() {
        running = true;
        while (running) {
            step();
        }
    }

    public void stop() {
        running = false;
    }

    private void executeInstruction(int opcode) {
        switch (opcode) {
            case 0x86: // LDAA immediate
                registers[A] = memory[registers[PC]++];
                updateFlags(registers[A]);
                break;

            case 0x96: // LDAA direct
                int addr = memory[registers[PC]++];
                registers[A] = memory[addr];
                updateFlags(registers[A]);
                break;

            case 0xB6: // LDAA extended
                addr = (memory[registers[PC]++] << 8) | memory[registers[PC]++];
                registers[A] = memory[addr];
                updateFlags(registers[A]);
                break;

            case 0x97: // STAA direct
                addr = memory[registers[PC]++];
                memory[addr] = registers[A];
                break;

            case 0xB7: // STAA extended
                addr = (memory[registers[PC]++] << 8) | memory[registers[PC]++];
                memory[addr] = registers[A];
                break;

            case 0x4F: // CLRA
                registers[A] = 0;
                updateFlags(0);
                break;

            case 0x5F: // CLRB
                registers[B] = 0;
                updateFlags(0);
                break;

            case 0x8B: // ADDA immediate
                int value = memory[registers[PC]++];
                int result = registers[A] + value;
                updateFlags(result);
                registers[A] = result & 0xFF;
                break;

            case 0x9B: // ADDA direct
                addr = memory[registers[PC]++];
                value = memory[addr];
                result = registers[A] + value;
                updateFlags(result);
                registers[A] = result & 0xFF;
                break;

            case 0x80: // SUBA immediate
                value = memory[registers[PC]++];
                result = registers[A] - value;
                updateFlags(result);
                registers[A] = result & 0xFF;
                break;

            case 0x90: // SUBA direct
                addr = memory[registers[PC]++];
                value = memory[addr];
                result = registers[A] - value;
                updateFlags(result);
                registers[A] = result & 0xFF;
                break;

            case 0x4C: // INCA
                registers[A] = (registers[A] + 1) & 0xFF;
                updateFlags(registers[A]);
                break;

            case 0x5C: // INCB
                registers[B] = (registers[B] + 1) & 0xFF;
                updateFlags(registers[B]);
                break;

            case 0x4A: // DECA
                registers[A] = (registers[A] - 1) & 0xFF;
                updateFlags(registers[A]);
                break;

            case 0x5A: // DECB
                registers[B] = (registers[B] - 1) & 0xFF;
                updateFlags(registers[B]);
                break;

            case 0x16: // TAB
                registers[B] = registers[A];
                updateFlags(registers[B]);
                break;

            case 0x17: // TBA
                registers[A] = registers[B];
                updateFlags(registers[A]);
                break;

            case 0x36: // PSHA
                memory[registers[SP]] = registers[A];
                registers[SP] = (registers[SP] - 1) & 0xFF;
                break;

            case 0x32: // PULA
                registers[SP] = (registers[SP] + 1) & 0xFF;
                registers[A] = memory[registers[SP]];
                updateFlags(registers[A]);
                break;

            case 0x37: // PSHB
                memory[registers[SP]] = registers[B];
                registers[SP] = (registers[SP] - 1) & 0xFF;
                break;

            case 0x33: // PULB
                registers[SP] = (registers[SP] + 1) & 0xFF;
                registers[B] = memory[registers[SP]];
                updateFlags(registers[B]);
                break;

            case 0x20: // BRA
                int offset = memory[registers[PC]++];
                if ((offset & 0x80) != 0) {
                    offset |= 0xFF00;
                }
                registers[PC] = (registers[PC] + offset) & 0xFFFF;
                break;

            case 0x27: // BEQ
                if (getFlag(ZERO)) {
                    offset = memory[registers[PC]++];
                    if ((offset & 0x80) != 0) {
                        offset |= 0xFF00;
                    }
                    registers[PC] = (registers[PC] + offset) & 0xFFFF;
                } else {
                    registers[PC]++;
                }
                break;

            case 0x26: // BNE
                if (!getFlag(ZERO)) {
                    offset = memory[registers[PC]++];
                    if ((offset & 0x80) != 0) {
                        offset |= 0xFF00;
                    }
                    registers[PC] = (registers[PC] + offset) & 0xFFFF;
                } else {
                    registers[PC]++;
                }
                break;

            case 0x01: // NOP
                break;

            default:
                System.out.println("Bilinmeyen opcode: " + String.format("%02X", opcode));
                break;
        }
    }

    private void updateFlags(int value) {
        // Zero flag
        if ((value & 0xFF) == 0) {
            flags |= ZERO;
        } else {
            flags &= ~ZERO;
        }

        // Negative flag
        if ((value & 0x80) != 0) {
            flags |= NEGATIVE;
        } else {
            flags &= ~NEGATIVE;
        }

        // Carry flag
        if (value > 0xFF) {
            flags |= CARRY;
        } else {
            flags &= ~CARRY;
        }

        // Overflow flag
        if ((value > 0x7F && value < 0x100) || (value < -0x80 && value > -0x100)) {
            flags |= OVERFLOW;
        } else {
            flags &= ~OVERFLOW;
        }

        // Half carry flag
        if ((value & 0x10) != 0) {
            flags |= HALF_CARRY;
        } else {
            flags &= ~HALF_CARRY;
        }
    }

    public int getRegister(int reg) {
        return registers[reg];
    }

    public void setRegister(int reg, int value) {
        registers[reg] = value & 0xFF;
    }

    public int getMemory(int address) {
        return memory[address];
    }

    public void setMemory(int address, int value) {
        memory[address] = value & 0xFF;
    }

    public boolean getFlag(int flag) {
        return (flags & flag) != 0;
    }

    public void setFlag(int flag, boolean value) {
        if (value) {
            flags |= flag;
        } else {
            flags &= ~flag;
        }
    }
}