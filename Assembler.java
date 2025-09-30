import java.util.ArrayList;
import java.util.List;

public class Assembler {
    private SymbolTable symbolTable;
    private int currentAddress;
    private List<String> errors;

    public Assembler() {
        symbolTable = new SymbolTable();
        errors = new ArrayList<>();
        currentAddress = 0;
    }

    public List<Instruction> parseAssembly(List<String> lines) {
        List<Instruction> instructions = new ArrayList<>();
        currentAddress = 0;
        symbolTable.clear();
        errors.clear();

        // İlk geçiş: Etiketleri topla
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("*"))
                continue;

            String[] parts = line.split("\\s+");
            String label = null;
            String mnemonic;
            String operand = "";

            if (parts.length == 3) {
                label = parts[0];
                mnemonic = parts[1];
                operand = parts[2];
            } else if (parts.length == 2) {
                mnemonic = parts[0];
                operand = parts[1];
            } else {
                mnemonic = parts[0];
            }

            // Etiket kontrolü
            if (label != null) {
                try {
                    symbolTable.addSymbol(label, currentAddress);
                } catch (AssemblerException e) {
                    errors.add("Satır " + (instructions.size() + 1) + ": " + e.getMessage());
                }
            }

            // Sözde komut kontrolü
            if (mnemonic.equalsIgnoreCase("ORG")) {
                try {
                    currentAddress = AddressingModeResolver.getOperandValue(operand);
                } catch (NumberFormatException e) {
                    errors.add("Satır " + (instructions.size() + 1) + ": Geçersiz ORG adresi");
                }
                continue;
            }

            instructions.add(new Instruction(label, mnemonic, operand));

            // Komut uzunluğunu hesapla
            String mode = AddressingModeResolver.resolve(operand);
            currentAddress += getInstructionLength(mnemonic, mode);
        }

        return instructions;
    }

    public List<String> generateObjectCode(List<Instruction> instructions) {
        List<String> objectCodeLines = new ArrayList<>();
        currentAddress = 0;

        for (Instruction inst : instructions) {
            String mnemonic = inst.getMnemonic();
            String operand = inst.getOperand();

            if (mnemonic.equalsIgnoreCase("ORG") || mnemonic.equalsIgnoreCase("END")) {
                objectCodeLines.add("; " + mnemonic + " " + operand);
                continue;
            }

            String mode = AddressingModeResolver.resolve(operand);

            // Komut geçerliliğini kontrol et
            if (!InstructionSet.isValidInstruction(mnemonic.toUpperCase(), mode)) {
                errors.add("Satır " + (objectCodeLines.size() + 1) +
                        ": Geçersiz komut veya adresleme modu: " + mnemonic + " " + operand);
                continue;
            }

            String opcode = InstructionSet.getOpcode(mnemonic.toUpperCase(), mode);
            String finalCode = opcode;

            if (operand != null && !operand.isEmpty()) {
                if (mode.equals("RELATIVE")) {
                    // Göreceli adresleme için offset hesapla
                    int targetAddress;
                    if (operand.startsWith("$")) {
                        targetAddress = AddressingModeResolver.getOperandValue(operand);
                    } else {
                        try {
                            targetAddress = symbolTable.getAddress(operand);
                        } catch (AssemblerException e) {
                            errors.add("Satır " + (objectCodeLines.size() + 1) + ": " + e.getMessage());
                            continue;
                        }
                    }
                    int offset = targetAddress - (currentAddress + 2);
                    finalCode += " " + String.format("%02X", offset & 0xFF);
                } else {
                    String operandClean = operand.replace("#", "").replace("$", "").replace(",X", "");
                    finalCode += " " + operandClean.toUpperCase();
                }
            }

            objectCodeLines.add(finalCode);
            currentAddress += getInstructionLength(mnemonic, mode);
        }

        return objectCodeLines;
    }

    private int getInstructionLength(String mnemonic, String mode) {
        switch (mode) {
            case "INHERENT":
                return 1;
            case "IMMEDIATE":
            case "DIRECT":
            case "RELATIVE":
                return 2;
            case "EXTENDED":
            case "INDEXED":
                return 3;
            default:
                return 1;
        }
    }

    public List<String> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
