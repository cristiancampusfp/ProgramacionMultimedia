// java
package com.example.calculadoracristian;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Calc";
    private TextView tvPantalla;
    private StringBuilder currentInput = new StringBuilder();
    private Double operand = null;
    private String pendingOp = null;
    private Double lastSecond = null; // para '=' repetido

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
        Log.i(TAG, "onCreate");

        tvPantalla = findViewById(R.id.tvPantalla);
        if (tvPantalla != null) updateDisplay("0");

        // Enlaces por ids conocidos (si existen)
        bindDigitsById();
        safeSetClick("btnDot", v -> appendDot());
        safeSetOperatorByText("btnPlus");
        safeSetOperatorByText("btnMinus");
        safeSetOperatorByText("btnMul");
        safeSetOperatorByText("btnDiv");
        safeSetClick("btnEquals", v -> computeResult());
        safeSetClick("btnClear", v -> clearAll());
        safeSetClick("btnBack", v -> backspace());

        // Enlace genérico: recorre todo el árbol y asigna por texto del botón
        wireButtonsFromHierarchy();
    }

    // ---------- Enlace genérico por jerarquía ----------
    private void wireButtonsFromHierarchy() {
        View root = getRootContainer();
        if (root != null) {
            traverseAndBind(root);
            Log.d(TAG, "wireButtonsFromHierarchy: completado");
        } else {
            Log.w(TAG, "wireButtonsFromHierarchy: root nulo");
        }
    }

    private View getRootContainer() {
        View root = findViewById(R.id.main);
        if (root == null) {
            View content = findViewById(android.R.id.content);
            if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0) {
                root = ((ViewGroup) content).getChildAt(0);
            } else {
                root = content;
            }
        }
        return root;
    }

    private void traverseAndBind(View v) {
        if (v instanceof Button) {
            bindButtonByLabel((Button) v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                traverseAndBind(vg.getChildAt(i));
            }
        }
    }

    private void bindButtonByLabel(Button b) {
        CharSequence cs = b.getText();
        String label = cs != null ? cs.toString().trim() : "";
        if (label.isEmpty()) return;

        String mapped = mapLabelToOp(label);
        if (mapped != null) {
            b.setOnClickListener(view -> setOperator(mapped));
            Log.d(TAG, "bind op by label: '" + label + "' -> '" + mapped + "'");
            return;
        }

        // Dígitos 0-9
        if (label.matches("[0-9]")) {
            b.setOnClickListener(view -> appendDigit(label));
            Log.d(TAG, "bind digit by label: '" + label + "'");
            return;
        }

        // Punto/coma decimal
        if (".".equals(label) || ",".equals(label)) {
            b.setOnClickListener(view -> appendDot());
            Log.d(TAG, "bind dot by label: '" + label + "'");
            return;
        }

        // Igual
        if ("=".equals(label)) {
            b.setOnClickListener(view -> computeResult());
            Log.d(TAG, "bind equals by label");
            return;
        }

        // Clear
        String lower = label.toLowerCase();
        if (lower.equals("c") || lower.equals("ac") || lower.equals("ce") || lower.contains("clear")) {
            b.setOnClickListener(view -> clearAll());
            Log.d(TAG, "bind clear by label: '" + label + "'");
            return;
        }

        // Backspace
        if ("←".equals(label) || "⌫".equals(label) || lower.equals("del") || lower.contains("back")) {
            b.setOnClickListener(view -> backspace());
            Log.d(TAG, "bind backspace by label: '" + label + "'");
        }
    }

    // ---------- Enlaces por id (si existen) ----------
    private void bindDigitsById() {
        int[] ids = new int[] {
                getIdSafe("btn0"), getIdSafe("btn1"), getIdSafe("btn2"),
                getIdSafe("btn3"), getIdSafe("btn4"), getIdSafe("btn5"),
                getIdSafe("btn6"), getIdSafe("btn7"), getIdSafe("btn8"),
                getIdSafe("btn9")
        };
        for (int i = 0; i < ids.length; i++) {
            int id = ids[i];
            if (id == 0) continue;
            Button b = findViewById(id);
            if (b != null) {
                final String d = String.valueOf(i);
                b.setOnClickListener(v -> appendDigit(d));
            }
        }
    }

    private int getIdSafe(String name) {
        try {
            int id = getResources().getIdentifier(name, "id", getPackageName());
            if (id == 0) Log.w(TAG, "getIdSafe: id no encontrado para " + name);
            return id;
        } catch (Exception e) {
            Log.w(TAG, "getIdSafe excepción para " + name, e);
            return 0;
        }
    }

    private void safeSetClick(String idName, View.OnClickListener listener) {
        int id = getIdSafe(idName);
        if (id == 0) return;
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(listener);
    }

    private void safeSetOperatorByText(String idName) {
        int id = getIdSafe(idName);
        if (id == 0) return;
        View v = findViewById(id);
        if (v instanceof Button) {
            v.setOnClickListener(view -> {
                String label = ((Button) view).getText().toString().trim();
                String op = mapLabelToOp(label);
                if (op != null) setOperator(op);
                else Toast.makeText(this, "Operador no reconocido: " + label, Toast.LENGTH_SHORT).show();
            });
        }
    }

    private String mapLabelToOp(String label) {
        if (label == null) return null;
        switch (label) {
            case "+": return "+";
            case "-":
            case "−":
            case "—": return "-";
            case "*":
            case "x":
            case "X":
            case "×": return "*";
            case "/":
            case "÷": return "/";
            default:
                String lower = label.toLowerCase();
                if (lower.contains("mul") || lower.contains("times")) return "*";
                if (lower.contains("div")) return "/";
                if (lower.contains("add") || lower.contains("plus")) return "+";
                if (lower.contains("sub") || lower.contains("minus")) return "-";
                return null;
        }
    }

    // ---------- Lógica de calculadora ----------
    private void appendDigit(String d) {
        if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && currentInput.indexOf(".") == -1) {
            if ("0".equals(d)) return;
            currentInput.setLength(0);
        }
        currentInput.append(d);
        updateDisplay(currentInput.toString());
    }

    private void appendDot() {
        if (currentInput.indexOf(".") == -1) {
            if (currentInput.length() == 0) currentInput.append("0");
            currentInput.append(".");
            updateDisplay(currentInput.toString());
        }
    }

    private void backspace() {
        if (currentInput.length() > 0) {
            currentInput.deleteCharAt(currentInput.length() - 1);
            updateDisplay(currentInput.length() == 0 ? "0" : currentInput.toString());
        }
    }

    private void setOperator(String op) {
        try {
            if (currentInput.length() > 0) {
                double value = Double.parseDouble(currentInput.toString());
                if (operand == null) {
                    operand = value;
                } else if (pendingOp != null) {
                    operand = applyOp(operand, value, pendingOp);
                } else {
                    operand = value;
                }
                currentInput.setLength(0);
                updateDisplay(formatNumber(operand));
            } else if (operand == null) {
                operand = 0.0;
                updateDisplay(formatNumber(operand));
            }
            pendingOp = op;
            lastSecond = null;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Entrada no válida", Toast.LENGTH_SHORT).show();
        } catch (ArithmeticException e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            clearAll();
        }
    }

    private void computeResult() {
        if (pendingOp == null) return;
        try {
            double second;
            if (currentInput.length() == 0) {
                second = (lastSecond != null) ? lastSecond : (operand != null ? operand : 0.0);
            } else {
                second = Double.parseDouble(currentInput.toString());
                lastSecond = second;
            }
            if (operand == null) operand = 0.0;
            double result = applyOp(operand, second, pendingOp);
            updateDisplay(formatNumber(result));
            operand = result;
            currentInput.setLength(0);
            pendingOp = null;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Entrada no válida", Toast.LENGTH_SHORT).show();
        } catch (ArithmeticException e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            clearAll();
        }
    }

    private double applyOp(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("División por cero");
                return a / b;
            default: return b;
        }
    }

    private void clearAll() {
        currentInput.setLength(0);
        operand = null;
        pendingOp = null;
        lastSecond = null;
        updateDisplay("0");
    }

    private void updateDisplay(String text) {
        if (tvPantalla != null) tvPantalla.setText(text);
    }

    private String formatNumber(double v) {
        if (v == (long) v) return String.format("%d", (long) v);
        else return String.format("%s", v);
    }
}
