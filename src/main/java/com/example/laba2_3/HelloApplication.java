package com.example.laba2_3;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class HelloApplication extends Application {
    static final int CELL_COUNT = 10;
    static final int CELL_SIZE = 20;
    static final int MINES = 5;

    private boolean firstClick = true;
    private Cell[][] field;
    private boolean win = false;
    private boolean loss = false;
    private GraphicsContext gc;

    class Cell {
        boolean isMine;
        boolean isOpen;
        boolean isFlag;
        int countMines;
    }

    @Override
    public void start(Stage stage) throws Exception {
        Canvas canvas = new Canvas(CELL_SIZE * CELL_COUNT, CELL_SIZE * CELL_COUNT);
        Pane pane = new Pane(canvas);
        Scene scene = new Scene(pane);
        stage.setTitle("Minesweeper (Laba 3)");
        stage.setScene(scene);

        this.gc = canvas.getGraphicsContext2D();
        generateField();
        drawField();

        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            int col = (int) (event.getX() / CELL_SIZE);
            int row = (int) (event.getY() / CELL_SIZE);

            if (row >= 0 && row < CELL_COUNT && col >= 0 && col < CELL_COUNT) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    onLeftClick(row, col);
                } else if (event.getButton() == MouseButton.SECONDARY) {
                    onRightClick(row, col);
                }
            }
        });

        stage.show();
    }

    private void generateField() {
        field = new Cell[CELL_COUNT][CELL_COUNT];

        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                field[i][j] = new Cell();
            }
        }

        int totalCells = CELL_COUNT * CELL_COUNT;
        List<Integer> cellIndices = new ArrayList<>(totalCells);
        for (int i = 0; i < totalCells; i++) {
            cellIndices.add(i);
        }

        Collections.shuffle(cellIndices);

        for (int i = 0; i < MINES; i++) {
            int randomIndex = cellIndices.get(i);
            int r = randomIndex / CELL_COUNT;
            int c = randomIndex % CELL_COUNT;
            field[r][c].isMine = true;
        }

        recalculateDigits();
    }

    private void recalculateDigits() {
        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                if (!field[i][j].isMine) {
                    field[i][j].countMines = countMines(i, j);
                }
            }
        }
    }

    private int countMines(int row, int col) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int newRow = row + dr;
                int newCol = col + dc;
                if (newRow >= 0 && newRow < CELL_COUNT && newCol >= 0 && newCol < CELL_COUNT) {
                    if (field[newRow][newCol].isMine) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private void onLeftClick(int row, int col) {
        if (win || loss || field[row][col].isFlag || field[row][col].isOpen) return;

        if (firstClick) {
            firstClick = false;
            repositionMine(row, col);
        }

        if (field[row][col].isMine) {
            showMinesAll();
        } else {
            openCell(row, col);
            checkWin();
        }

        drawField();

        if (win) drawWin();
        if (loss) drawLoss();
    }

    private void openCell(int row, int col) {
        if (row < 0 || row >= CELL_COUNT || col < 0 || col >= CELL_COUNT) return;
        if (field[row][col].isOpen || field[row][col].isFlag || field[row][col].isMine) return;

        field[row][col].isOpen = true;

        if (field[row][col].countMines == 0) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    openCell(row + dr, col + dc);
                }
            }
        }
    }

    private void repositionMine(int row, int col) {
        if (field[row][col].isMine) {
            field[row][col].isMine = false;
            Random random = new Random();
            int newRow, newCol;

            do {
                newRow = random.nextInt(CELL_COUNT);
                newCol = random.nextInt(CELL_COUNT);
            } while (field[newRow][newCol].isMine || (newRow == row && newCol == col));

            field[newRow][newCol].isMine = true;
            recalculateDigits();
        }
    }

    public void showMinesAll() {
        loss = true;
        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                if (!field[i][j].isFlag && field[i][j].isMine) {
                    field[i][j].isOpen = true;
                }
            }
        }
    }

    private void onRightClick(int row, int col) {
        if (win || loss || field[row][col].isOpen) return;

        field[row][col].isFlag = !field[row][col].isFlag;
        drawField();
    }

    private void checkWin() {
        boolean won = true;
        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                if (!field[i][j].isMine && !field[i][j].isOpen) {
                    won = false;
                    break;
                }
            }
            if (!won) break;
        }
        if (won) {
            win = true;
        }
    }

    private void drawField() {
        gc.setFill(Color.web("#BDBDBD"));
        gc.fillRect(0, 0, CELL_SIZE * CELL_COUNT, CELL_SIZE * CELL_COUNT);

        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                Cell cell = field[i][j];
                double x = j * CELL_SIZE;
                double y = i * CELL_SIZE;

                if (cell.isOpen) {
                    if (cell.isMine) {
                        drawMine(x, y);
                    } else {
                        gc.setFill(Color.web("#E0E0E0"));
                        gc.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                        gc.setStroke(Color.web("#9E9E9E"));
                        gc.setLineWidth(1);
                        gc.strokeRect(x, y, CELL_SIZE, CELL_SIZE);

                        if (cell.countMines > 0) {
                            drawNumber(x, y, cell.countMines);
                        }
                    }
                } else if (cell.isFlag) {
                    drawFlag(x, y);
                } else {
                    draw3DButton(x, y);
                }
            }
        }
    }

    private void draw3DButton(double x, double y) {
        gc.setFill(Color.web("#BDBDBD"));
        gc.fillRect(x, y, CELL_SIZE, CELL_SIZE);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeLine(x, y, x + CELL_SIZE, y);
        gc.strokeLine(x, y, x, y + CELL_SIZE);

        gc.setStroke(Color.web("#7B7B7B"));
        gc.strokeLine(x + CELL_SIZE - 1, y, x + CELL_SIZE - 1, y + CELL_SIZE);
        gc.strokeLine(x, y + CELL_SIZE - 1, x + CELL_SIZE, y + CELL_SIZE - 1);
    }

    private void drawNumber(double x, double y, int count) {
        Color numColor = switch (count) {
            case 1 -> Color.BLUE;
            case 2 -> Color.web("#388E3C");
            case 3 -> Color.RED;
            case 4 -> Color.web("#1A237E");
            case 5 -> Color.web("#7B1FA2");
            default -> Color.web("#006064");
        };

        gc.save();
        gc.setFill(numColor);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, CELL_SIZE * 0.65));

        String countStr = Integer.toString(count);
        gc.fillText(countStr, x + CELL_SIZE * 0.32, y + CELL_SIZE * 0.72);
        gc.restore();
    }

    private void drawMine(double x, double y) {
        gc.setFill(Color.web("#EF5350"));
        gc.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        gc.setStroke(Color.web("#9E9E9E"));
        gc.strokeRect(x, y, CELL_SIZE, CELL_SIZE);

        gc.setFill(Color.BLACK);
        double r = CELL_SIZE * 0.5;
        double cx = x + r;
        double cy = y + r;

        gc.fillOval(cx - r*0.5, cy - r*0.5, r, r);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeLine(cx - r*0.7, cy, cx + r*0.7, cy);
        gc.strokeLine(cx, cy - r*0.7, cx, cy + r*0.7);

        gc.setFill(Color.WHITE);
        gc.fillOval(cx - r*0.2, cy - r*0.2, r*0.2, r*0.2);
    }

    private void drawFlag(double x, double y) {
        draw3DButton(x, y);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeLine(x + CELL_SIZE * 0.35, y + CELL_SIZE * 0.25, x + CELL_SIZE * 0.35, y + CELL_SIZE * 0.75);
        gc.strokeLine(x + CELL_SIZE * 0.25, y + CELL_SIZE * 0.75, x + CELL_SIZE * 0.6, y + CELL_SIZE * 0.75);

        gc.setFill(Color.RED);
        double[] xPoints = { x + CELL_SIZE * 0.35, x + CELL_SIZE * 0.7, x + CELL_SIZE * 0.35 };
        double[] yPoints = { y + CELL_SIZE * 0.25, y + CELL_SIZE * 0.4, y + CELL_SIZE * 0.5 };
        gc.fillPolygon(xPoints, yPoints, 3);
    }

    private void drawWin() {
        drawEndGameOverlay("Вы победили!", Color.web("#2E7D32"));
    }

    private void drawLoss() {
        drawEndGameOverlay("Взрыв! ИГРА ОКОНЧЕНА", Color.web("#C62828"));
    }

    private void drawEndGameOverlay(String text, Color bannerColor) {
        gc.save();
        gc.getCanvas().toFront();

        double totalWidth = CELL_SIZE * CELL_COUNT;
        double totalHeight = CELL_SIZE * CELL_COUNT;

        gc.setFill(Color.rgb(0, 0, 0, 0.4));
        gc.fillRect(0, 0, totalWidth, totalHeight);

        double bannerH = CELL_SIZE * 1.8;
        double bannerY = totalHeight / 2.0 - bannerH / 2.0;
        gc.setFill(bannerColor);
        gc.fillRect(0, bannerY, totalWidth, bannerH);


        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRect(0, bannerY, totalWidth, bannerH);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, CELL_SIZE * 0.65));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

        gc.fillText(text, totalWidth / 2.0, bannerY + bannerH * 0.62);

        gc.restore();
    }
    public static void main(String[] args) {
        launch(args);
    }
}