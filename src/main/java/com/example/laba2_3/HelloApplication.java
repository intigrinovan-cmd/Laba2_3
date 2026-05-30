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
import java.util.List;
import java.util.Random;

public class HelloApplication extends Application {
    static final int CELL_COUNT = 10;
    static final int CELL_SIZE = 20;
    static final int MINES = 5;


    private boolean firstClick = true;
    private Cell[][] field;
    private boolean Win = false;
    private boolean Loss = false;
    private GraphicsContext gc;

    class Cell {
        boolean isMine;
        boolean isOpen;
        boolean isFlag;
        int CountMines;
    }


    @Override
    public void start(Stage stage) throws Exception {
        Canvas canvas = new Canvas(CELL_SIZE * CELL_COUNT, CELL_SIZE * CELL_COUNT);
        Pane pane = new Pane(canvas);
        Scene scene = new Scene(pane);
        stage.setTitle("laba3");
        stage.setScene(scene);

        this.gc = canvas.getGraphicsContext2D();
        generateField();
        drawField();

        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            int x = (int) (event.getX() / CELL_SIZE);
            int y = (int) (event.getY() / CELL_SIZE);

            if (event.getButton() == MouseButton.PRIMARY) {
                if (x >= 0 && x < CELL_COUNT && y >= 0 && y < CELL_COUNT) {
                    onLeftClick(y, x);
                }
            }
            else if (event.getButton() == MouseButton.SECONDARY) {
                if (x >= 0 && x < CELL_COUNT && y >= 0 && y < CELL_COUNT) {
                    onRightClick(y, x);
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

        Random random = new Random();
        List<int[]> minesPositions = new ArrayList<>();

        while(minesPositions.size() < MINES){
            int x = random.nextInt(CELL_COUNT);
            int y = random.nextInt(CELL_COUNT);
            if (!field[x][y].isMine && !minesPositions.contains(new int[]{x,y})) {
                field[x][y].isMine = true;
                minesPositions.add(new int[] {x, y});
            }
        }

        for (int i = 0; i < CELL_COUNT; i++) {
            for (int j = 0; j < CELL_COUNT; j++) {
                if (!field[i][j].isMine) {
                    field[i][j].CountMines = countMines(i,j);
                }
            }
        }
    }

    private int countMines(int x, int y) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++){
                int newX = x + dx, newY = y + dy;
                if((newX >= 0) && (newX < CELL_COUNT) && (newY>=0) && (newY<CELL_COUNT) && (field[newX][newY].isMine)){
                    count++;
                }
            }
        return count;
    }

    private void onLeftClick(int x, int y) {
        if (Win || Loss || field[x][y].isFlag || field[x][y].isOpen) return;

        if(firstClick){
            firstClick=false;
            repositionMine(x,y);
        }

        field[x][y].isOpen =true;

        if(field[x][y].isMine){
            showMinesAll();
        }else{
            if (field[x][y].CountMines == 0) {
                openNeighbors(x, y);
            }
            checkWin();
        }
        drawField();

        if (Win) {
            drawWin();
        }
        if (Loss) {
            drawLoss();
        }
    }

    private void openNeighbors(int x, int y ) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int newX = x + dx;
                int newY = y + dy;

                if (newX >= 0 && newX < field.length && newY >= 0 && newY < field[0].length) {
                    if (!field[newX][newY].isOpen && !field[newX][newY].isFlag) {
                        field[newX][newY].isOpen = true;
                        if (field[newX][newY].CountMines == 0 && !field[newX][newY].isMine) {
                            openNeighbors(newX, newY);
                        }
                    }
                }
            }
        }
    }

    private void repositionMine(int x, int y){
        if(field[x][y].isMine){
            field[x][y].isMine = false;
            Random random = new Random();
            int newX;
            int newY;
            do{
                newX = random.nextInt(CELL_COUNT);
                newY = random.nextInt(CELL_COUNT);
            }while(!field[newX][newY].isMine);
            field[newX][newY].isMine = true;
        }
    }

    public void showMinesAll(){
        for(Cell[] cells : field){
            for(Cell cell : cells){
                if(!cell.isFlag && cell.isMine){
                    cell.isOpen =true;
                    Loss = true;
                }
            }
        }
    }

    private void onRightClick(int x, int y) {
        if (Win || Loss || field[x][y].isOpen) return;

        field[x][y].isFlag =!field[x][y].isFlag;
        drawField();
    }

    private void checkWin() {
        boolean won=true;
        for(Cell[] cells : field){
            for(Cell cell : cells){
                if(!cell.isMine && !cell.isOpen){
                    won=false;
                    break;
                }
            }
            if (!won) break;
        }
        if(won){
            Win = true;
        }
    }


    private void drawField() {
        for(int i = 0; i < CELL_COUNT; i++){
            for(int j = 0; j < CELL_COUNT; j++){
                Cell cell = field[i][j];

                if(cell.isOpen){
                    if(cell.isMine){
                        drawMine(i, j);
                    }else{
                        gc.setFill(Color.WHITE);
                        gc.fillRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
                        gc.strokeRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
                        if (cell.CountMines == 0) {
                            continue;
                        }
                        String countStr = Integer.toString(cell.CountMines);
                        gc.strokeText(countStr,j*CELL_SIZE + CELL_SIZE / 2 - 5, i*CELL_SIZE + CELL_SIZE / 2 + 5);
                    }
                }else if(cell.isFlag){
                    drawFlag(i, j);
                }else{
                    gc.setFill(Color.GRAY);
                    gc.setStroke(Color.BLACK);
                    gc.fillRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
                    gc.strokeRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
                }
            }
        }
    }

    private void drawMine(int i, int j){
        gc.setFill(Color.WHITE);
        gc.fillRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
        gc.setFill(Color.BLACK);
        gc.setStroke(Color.BLACK);
        gc.strokeRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
        gc.fillOval(j*CELL_SIZE+5,i*CELL_SIZE+5,CELL_SIZE-10,CELL_SIZE-10);
    }

    private void drawFlag(int i, int j){
        gc.setFill(Color.RED);
        gc.fillRect(j*CELL_SIZE,i*CELL_SIZE,CELL_SIZE,CELL_SIZE);
        gc.strokeLine(j*CELL_SIZE+5,i*CELL_SIZE+5,j*CELL_SIZE+CELL_SIZE-5,i*CELL_SIZE+CELL_SIZE-5);
        gc.strokeLine(j*CELL_SIZE+CELL_SIZE-5,i*CELL_SIZE+5,j*CELL_SIZE+5,i*CELL_SIZE+CELL_SIZE-5);
    }

    private void drawWin(){
        gc.save();
        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, CELL_SIZE));
        gc.fillText("Победа!!!",CELL_SIZE * CELL_COUNT / 2 - CELL_SIZE*3, CELL_SIZE * CELL_COUNT / 2);
        gc.restore();
    }

    private void drawLoss(){
        gc.save();
        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, CELL_SIZE));
        gc.fillText("Проигрыш(",CELL_SIZE * CELL_COUNT / 2 - CELL_SIZE*3, CELL_SIZE * CELL_COUNT / 2);
        gc.restore();
    }
}
