import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.border.Border;
import javax.swing.border.BevelBorder;
import javax.swing.BorderFactory; 
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter; 
import java.util.concurrent.*;
import java.util.Random;


public class minesweeper extends JFrame implements ActionListener{
    static boolean[][] bombs = new boolean[9][9];
    static boolean[][] reveal = new boolean[9][9];
    static int[][] adjacent = new int[9][9];
    private JButton[][] buttons;
    private Timer shakeTimer;
    private int originalX, originalY;
    private final int SHAKE_MAGNITUDE = 2;
    private final int SHAKE_DURATION = 700;
    
    public minesweeper() {
        setTitle("Minesweeper");
        setSize(300, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(bombs.length, bombs[0].length));
        buttons = new JButton[bombs.length][bombs[0].length];
        for (int r = 0; r < bombs.length; r++) {
            for (int c = 0; c < bombs[0].length; c++) {
                buttons[r][c] = new JButton();
                buttons[r][c].putClientProperty("row", r);
                buttons[r][c].putClientProperty("col", c);
                buttons[r][c].setBackground(new Color(126, 126, 126));
                buttons[r][c].addActionListener(this);
                if(reveal[r][c]) {
                buttons[r][c].setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
                Border outer = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
                Border inner = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
                buttons[r][c].setBorder(BorderFactory.createCompoundBorder(outer, inner));
                if(bombs[r][c]) buttons[r][c].setText("💣");
                else buttons[r][c].setText(String.valueOf(adjacent[r][c]));
                }
                else {
                buttons[r][c].setFont(new Font(Font.SANS_SERIF, Font.BOLD, 5000));
                Border outer = BorderFactory.createBevelBorder(BevelBorder.RAISED);
                Border inner = BorderFactory.createBevelBorder(BevelBorder.RAISED);
                buttons[r][c].setBorder(BorderFactory.createCompoundBorder(outer, inner));
                if(bombs[r][c]) buttons[r][c].setText("💣");
                else buttons[r][c].setText(String.valueOf(adjacent[r][c]));
                }
                panel.add(buttons[r][c]);
            }
        }
        add(panel);
        setVisible(true);
    }
    
    public static void main(String[] args) {
        revealini();
        hatchbombs();
        printgrid();
        new minesweeper();
    }
    

    public void revealbomb() {
        for(int r = 0; r < bombs.length; r++) {
            for(int c = 0; c < bombs[0].length; c++) {
              if(bombs[r][c]) reveal[r][c] = true;
            }
        }
    }
    
     public static void revealall() {
        for(int r = 0; r < reveal.length; r++) {
            for(int c = 0; c < reveal[0].length; c++) {
                reveal[r][c] = true;
            }
        }
    }
    
    public static boolean floodfill(int r, int c) {
        if((r >= adjacent.length) || (c >= adjacent[0].length)) return false;
        if((r < 0) || (c < 0)) return false;
        if(adjacent[r][c] != 0) {
            reveal[r][c] = true;
            return false;}
        if(reveal[r][c] == true) return false;
        if(adjacent[r][c] == 0) {
            reveal[r][c] = true;
            floodfill(r-1,c-1);
            floodfill(r-1,c);
            floodfill(r-1,c+1);
            floodfill(r,c+1);
            floodfill(r,c-1);
            floodfill(r+1,c);
            floodfill(r+1,c+1);
            floodfill(r+1,c-1);
        }
        return false;
    }
    
    public void refreshBoard() {
        JPanel panel = new JPanel(new GridLayout(bombs.length, bombs[0].length));
        for (int r = 0; r < bombs.length; r++) {
            for (int c = 0; c < bombs[0].length; c++) {
                JButton button = buttons[r][c];
                button.putClientProperty("row", r);
                button.putClientProperty("col", c);
                button.setBackground(new Color(126, 126, 126));
                button.removeActionListener(this);
                button.addActionListener(this);
    
                if(reveal[r][c]) {
                    button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
                    Border outer = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
                    Border inner = BorderFactory.createBevelBorder(BevelBorder.LOWERED);
                    button.setBorder(BorderFactory.createCompoundBorder(outer, inner));
                    if(bombs[r][c]) button.setText("💣");
                    else button.setText(String.valueOf(adjacent[r][c]));
                } else {
                    button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 5000));
                    Border outer = BorderFactory.createBevelBorder(BevelBorder.RAISED);
                    Border inner = BorderFactory.createBevelBorder(BevelBorder.RAISED);
                    button.setBorder(BorderFactory.createCompoundBorder(outer, inner));
                    if(bombs[r][c]) button.setText("💣");
                    else button.setText(String.valueOf(adjacent[r][c]));
                }
                panel.add(button);
            }
        }
        getContentPane().removeAll();
        add(panel);
        revalidate();
        repaint();
    }


    
    public static void hatchbombs() {
        //int count = 0;
        for(int r = 0; r < bombs.length; r++) {
            for(int c = 0; c < bombs[0].length; c++) {
                if((int)(Math.random()*8 + 1) == 1) {
                   bombs[r][c] = true;
                   //count++;
                }
                //System.out.print(bombs[r][c] + " ");
            }
            //System.out.println();
        }
        //System.out.println(count);
    }
    
    public static void printgrid() {
       for(int r = 0; r < adjacent.length; r=r+1) {
           for(int c = 0; c < adjacent[0].length; c=c+1) {
               if (bombs[r][c]) {
                    adjacent[r][c] = -1;
                }
                int count = 0;
                int rows = bombs.length;
                int cols = bombs[0].length;
                 for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int r_ = r + i;
                        int c_ = c + j;
                        if (r_ >= 0 && r_ < rows && c_ >= 0 && c_ < cols) {
                            if (bombs[r_][c_]) {
                                count++;
                            }
                        }
                    }
                }
                
                if(!bombs[r][c]) {
                adjacent[r][c] =  count;
                }
            }
        }
        /*for(int r = 0; r < adjacent.length; r++) {
            for(int c = 0; c < adjacent[0].length; c++) {
               // reveal[1][1] = true;
                if(reveal[r][c]) {
                if(adjacent[r][c] == -1) System.out.print("@ ");
                else System.out.print(adjacent[r][c] + " ");
                }
                else {
                    System.out.print("? ");
                }
                }
                System.out.println();
        }*/
    }
    
    public static void revealini() {
        for(int r = 0; r < reveal.length; r++) {
            for(int c = 0; c < reveal[0].length; c++) {
                reveal[r][c] = false;
            }
        }
    }
    
    public static boolean checkwin() {
        boolean allr = true;
        boolean rtn = false;
        for(int r = 0; r < bombs.length; r++) {
            for(int c = 0; c < bombs[0].length; c++) {
                if(!bombs[r][c] && !reveal[r][c]) allr = false;
            }
        }
        if(allr) rtn = true;
        return rtn;
    }
    
    
    @Override
    public void actionPerformed(ActionEvent e) {
        //MouseEvent anEvent = new MouseEvent();
        JButton clickedButton = (JButton) e.getSource();
        int r = (int) clickedButton.getClientProperty("row");
        int c = (int) clickedButton.getClientProperty("col");
        if (clickedButton.getText().equals("💣")) {
            startShake();
            revealbomb();
            refreshBoard();
            JOptionPane.showMessageDialog(this, "Bomb!");
            ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
            executor.schedule(() -> {
                setVisible(false);
            }, 2, TimeUnit.SECONDS);
        }
        else if(clickedButton.getText().equals("0")) {
            floodfill(r,c);
            refreshBoard();
        }
       // else if (anEvent.getButton() == MouseEvent.BUTTON3) {
            
        //}
        else {
            reveal[r][c] = true;
            refreshBoard();
        }
        if(checkwin()) {
            startShake();
            revealall();
            refreshBoard();
            JOptionPane.showMessageDialog(this, "You Won!");
            ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
            executor.schedule(() -> {
            setVisible(false);
            }, 2, TimeUnit.SECONDS);
        }
    }
    
    public void startShake() {
        originalX = getX();
        originalY = getY();

        if (shakeTimer != null && shakeTimer.isRunning()) {
            return;
        }

        Random random = new Random();
        shakeTimer = new Timer(30, new ActionListener() { 
            long startTime = System.currentTimeMillis();

            @Override
            public void actionPerformed(ActionEvent e) {
                if (System.currentTimeMillis() - startTime < SHAKE_DURATION) {
                    int offsetX = random.nextInt(SHAKE_MAGNITUDE * 2) - SHAKE_MAGNITUDE;
                    int offsetY = random.nextInt(SHAKE_MAGNITUDE * 2) - SHAKE_MAGNITUDE;
                    
                    setLocation(originalX + offsetX, originalY + offsetY);
                } else {
                    shakeTimer.stop();
                    setLocation(originalX, originalY);
                }
            }
        });
        shakeTimer.start();
    }
         
}   
       
    