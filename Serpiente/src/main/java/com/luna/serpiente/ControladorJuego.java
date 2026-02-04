package com.luna.serpiente;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import javafx.scene.paint.Color;
import java.util.*;

public class ControladorJuego {
    
    // CONSTANTES PARA CUADRÍCULA
    private static final int TAMANO_CELDA = 20;
    private static final int ANCHO_CELDAS = 40;  // 800 / 20
    private static final int ALTO_CELDAS = 27;   // (600-60) / 20
    
    @FXML private Pane panelJuego;
    @FXML private Label etiquetaPuntuacion;
    @FXML private Label etiquetaModo;
    @FXML private Label etiquetaLongitud;
    @FXML private Label etiquetaEstado;
    @FXML private Button botonPausa;
    @FXML private Button botonMenu;
    
    // SERPIENTE
    private List<int[]> serpiente = new ArrayList<>();
    private int dirX = 1;
    private int dirY = 0;
    private double velocidad = 0.12;
    
    // COMIDA (MÁS MANZANAS BUENAS)
    private List<int[]> comidaBuena = new ArrayList<>();
    private List<int[]> comidaMala = new ArrayList<>();
    
    // JUEGO
    private int puntuacion = 0;
    private int vidas = 3;
    private String modoControl = "";
    private boolean juegoActivo = true;
    private boolean pausado = false;
    private long ultimoMovimiento = 0;
    private AnimationTimer bucleJuego;
    
    public void configurarModo(String modo) {
        this.modoControl = modo;
        etiquetaModo.setText("Modo: " + modo);
        iniciarJuego();
    }
    
    @FXML
    private void initialize() {
        botonPausa.setOnAction(e -> togglePausa());
        botonMenu.setOnAction(e -> volverMenu());
        
        panelJuego.setFocusTraversable(true);
        panelJuego.requestFocus();
    }
    
    private void iniciarJuego() {
        if (bucleJuego != null) {
            bucleJuego.stop();
        }
        
        // LIMPIAR
        panelJuego.getChildren().clear();
        serpiente.clear();
        comidaBuena.clear();
        comidaMala.clear();
        
        // INICIALIZAR SERPIENTE
        int startX = ANCHO_CELDAS / 2;
        int startY = ALTO_CELDAS / 2;
        
        serpiente.add(new int[]{startX, startY});
        serpiente.add(new int[]{startX - 1, startY});
        serpiente.add(new int[]{startX - 2, startY});
        serpiente.add(new int[]{startX - 3, startY});
        
        // DIBUJAR SERPIENTE
        dibujarSerpiente();
        
        // GENERAR MÁS COMIDA BUENA INICIAL
        for (int i = 0; i < 5; i++) {
            generarComidaBuena();
        }
        
        // GENERAR COMIDA MALA 
        for (int i = 0; i < 100; i++) {
            generarComidaMala();
        }
        
        // CONTROLES
        configurarControles();
        
        bucleJuego = new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                if (!pausado && juegoActivo) {
                    double segundos = (ahora - ultimoMovimiento) / 1_000_000_000.0;
                    
                    if (segundos >= velocidad) {
                        moverEnCuadricula();
                        verificarComida();
                        actualizarUI();
                        ultimoMovimiento = ahora;
                    }
                }
            }
        };
        bucleJuego.start();
        ultimoMovimiento = System.nanoTime();
    }
    
    private void dibujarSerpiente() {
        // Limpiar serpiente anterior
        panelJuego.getChildren().removeIf(node -> node instanceof Rectangle && 
            ((Rectangle)node).getFill() == Color.GREEN || 
            ((Rectangle)node).getFill() == Color.LIME);
        
        // Dibujar cabeza
        int[] cabeza = serpiente.get(0);
        Rectangle cabezaRect = new Rectangle(TAMANO_CELDA, TAMANO_CELDA, Color.GREEN);
        cabezaRect.setX(cabeza[0] * TAMANO_CELDA);
        cabezaRect.setY(cabeza[1] * TAMANO_CELDA + 60);
        cabezaRect.setStroke(Color.DARKGREEN);
        cabezaRect.setStrokeWidth(2);
        panelJuego.getChildren().add(cabezaRect);
        
        // Dibujar cuerpo
        for (int i = 1; i < serpiente.size(); i++) {
            int[] segmento = serpiente.get(i);
            Rectangle cuerpoRect = new Rectangle(TAMANO_CELDA, TAMANO_CELDA, Color.LIME);
            cuerpoRect.setX(segmento[0] * TAMANO_CELDA);
            cuerpoRect.setY(segmento[1] * TAMANO_CELDA + 60);
            cuerpoRect.setStroke(Color.DARKGREEN);
            cuerpoRect.setStrokeWidth(1);
            panelJuego.getChildren().add(cuerpoRect);
        }
    }
    
    private void dibujarComidaBuena() {
        // Limpiar comida buena anterior
        panelJuego.getChildren().removeIf(node -> node instanceof Rectangle && 
            ((Rectangle)node).getFill() == Color.YELLOW);
        
        // Dibujar todas las comidas buenas
        for (int[] comida : comidaBuena) {
            Rectangle comidaRect = new Rectangle(TAMANO_CELDA, TAMANO_CELDA, Color.YELLOW);
            comidaRect.setX(comida[0] * TAMANO_CELDA);
            comidaRect.setY(comida[1] * TAMANO_CELDA + 60);
            comidaRect.setStroke(Color.GOLD);
            comidaRect.setStrokeWidth(2);
            panelJuego.getChildren().add(comidaRect);
        }
    }
    
    private void dibujarComidaMala() {
        // Limpiar comida mala anterior
        panelJuego.getChildren().removeIf(node -> node instanceof Rectangle && 
            ((Rectangle)node).getFill() == Color.RED);
        
        // Dibujar todas las comidas malas
        for (int[] comida : comidaMala) {
            Rectangle comidaRect = new Rectangle(TAMANO_CELDA, TAMANO_CELDA, Color.RED);
            comidaRect.setX(comida[0] * TAMANO_CELDA);
            comidaRect.setY(comida[1] * TAMANO_CELDA + 60);
            comidaRect.setStroke(Color.DARKRED);
            comidaRect.setStrokeWidth(2);
            panelJuego.getChildren().add(comidaRect);
        }
    }
    
    private void generarComidaBuena() {
        int x, y;
        boolean posicionValida;
        int intentos = 0;
        
        do {
            x = (int)(Math.random() * ANCHO_CELDAS);
            y = (int)(Math.random() * ALTO_CELDAS);
            posicionValida = true;
            
            // No puede estar en la serpiente
            for (int[] segmento : serpiente) {
                if (segmento[0] == x && segmento[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            // No puede estar en otra comida buena
            for (int[] comida : comidaBuena) {
                if (comida[0] == x && comida[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            // No puede estar en comida mala
            for (int[] comida : comidaMala) {
                if (comida[0] == x && comida[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            intentos++;
            if (intentos > 100) {
                // Si no encuentra posición después de 100 intentos, salir
                return;
            }
        } while (!posicionValida);
        
        comidaBuena.add(new int[]{x, y});
        dibujarComidaBuena();
    }
    
    private void generarComidaMala() {
        int x, y;
        boolean posicionValida;
        int intentos = 0;
        
        do {
            x = (int)(Math.random() * ANCHO_CELDAS);
            y = (int)(Math.random() * ALTO_CELDAS);
            posicionValida = true;
            
            // No puede estar en la serpiente
            for (int[] segmento : serpiente) {
                if (segmento[0] == x && segmento[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            // No puede estar en comida buena
            for (int[] comida : comidaBuena) {
                if (comida[0] == x && comida[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            // No puede estar en otra comida mala
            for (int[] comida : comidaMala) {
                if (comida[0] == x && comida[1] == y) {
                    posicionValida = false;
                    break;
                }
            }
            
            intentos++;
            if (intentos > 100) {
                return;
            }
        } while (!posicionValida);
        
        comidaMala.add(new int[]{x, y});
        dibujarComidaMala();
    }
    
    private void configurarControles() {
        // TECLADO
        panelJuego.setOnKeyPressed(e -> {
            if (pausado || !juegoActivo) return;
            
            switch(e.getCode()) {
                case UP:
                case W:
                    if (dirY != 1) {
                        dirX = 0;
                        dirY = -1;
                    }
                    break;
                case DOWN:
                case S:
                    if (dirY != -1) {
                        dirX = 0;
                        dirY = 1;
                    }
                    break;
                case LEFT:
                case A:
                    if (dirX != 1) {
                        dirX = -1;
                        dirY = 0;
                    }
                    break;
                case RIGHT:
                case D:
                    if (dirX != -1) {
                        dirX = 1;
                        dirY = 0;
                    }
                    break;
            }
        });
        
        // RATÓN
        panelJuego.setOnMouseClicked(e -> {
            if (pausado || !juegoActivo || serpiente.isEmpty()) return;
            
            int[] cabeza = serpiente.get(0);
            double cabezaX = cabeza[0] * TAMANO_CELDA + TAMANO_CELDA/2;
            double cabezaY = cabeza[1] * TAMANO_CELDA + 60 + TAMANO_CELDA/2;
            
            double clickX = e.getX();
            double clickY = e.getY();
            double dx = clickX - cabezaX;
            double dy = clickY - cabezaY;
            
            if (Math.abs(dx) > Math.abs(dy)) {
                // Horizontal
                if (dx > 0 && dirX != -1) {
                    dirX = 1;
                    dirY = 0;
                } else if (dx < 0 && dirX != 1) {
                    dirX = -1;
                    dirY = 0;
                }
            } else {
                // Vertical
                if (dy > 0 && dirY != -1) {
                    dirX = 0;
                    dirY = 1;
                } else if (dy < 0 && dirY != 1) {
                    dirX = 0;
                    dirY = -1;
                }
            }
        });
        
        // TÁCTIL
        panelJuego.setOnTouchPressed(e -> {
            if (pausado || !juegoActivo) return;
            double startX = e.getTouchPoint().getX();
            double startY = e.getTouchPoint().getY();
            
            panelJuego.setOnTouchReleased(e2 -> {
                double endX = e2.getTouchPoint().getX();
                double endY = e2.getTouchPoint().getY();
                double dx = endX - startX;
                double dy = endY - startY;
                
                if (Math.abs(dx) > 30 || Math.abs(dy) > 30) {
                    if (Math.abs(dx) > Math.abs(dy)) {
                        if (dx > 0 && dirX != -1) {
                            dirX = 1; dirY = 0;
                        } else if (dx < 0 && dirX != 1) {
                            dirX = -1; dirY = 0;
                        }
                    } else {
                        if (dy > 0 && dirY != -1) {
                            dirX = 0; dirY = 1;
                        } else if (dy < 0 && dirY != 1) {
                            dirX = 0; dirY = -1;
                        }
                    }
                }
            });
        });
    }
    
    private void moverEnCuadricula() {
        if (serpiente.isEmpty()) return;
        
        int[] cabeza = serpiente.get(0);
        int nuevaX = cabeza[0] + dirX;
        int nuevaY = cabeza[1] + dirY;
        
        // TELETRANSPORTE EN BORDES
        if (nuevaX < 0) nuevaX = ANCHO_CELDAS - 1;
        if (nuevaX >= ANCHO_CELDAS) nuevaX = 0;
        if (nuevaY < 0) nuevaY = ALTO_CELDAS - 1;
        if (nuevaY >= ALTO_CELDAS) nuevaY = 0;
        
        for (int i = serpiente.size() - 1; i > 0; i--) {
            int[] anterior = serpiente.get(i - 1);
            int[] actual = serpiente.get(i);
            actual[0] = anterior[0];
            actual[1] = anterior[1];
        }
        
        cabeza[0] = nuevaX;
        cabeza[1] = nuevaY;
        
        dibujarSerpiente();
    }
    
    private void verificarComida() {
        if (serpiente.isEmpty()) return;
        
        int[] cabeza = serpiente.get(0);
        
        // COMIDA BUENA
        Iterator<int[]> iterBueno = comidaBuena.iterator();
        while (iterBueno.hasNext()) {
            int[] comida = iterBueno.next();
            
            if (cabeza[0] == comida[0] && cabeza[1] == comida[1]) {
                puntuacion += 10;
                
                // Añadir nuevo segmento
                int[] ultimo = serpiente.get(serpiente.size() - 1);
                serpiente.add(new int[]{ultimo[0], ultimo[1]});

                iterBueno.remove();
                
                generarComidaBuena();
                
                // Aumentar velocidad
                if (serpiente.size() % 10 == 0) {
                    velocidad *= 0.9;
                }
                
                break;
            }
        }
        
        // COMIDA MALA
        Iterator<int[]> iterMalo = comidaMala.iterator();
        while (iterMalo.hasNext()) {
            int[] comida = iterMalo.next();
            
            if (cabeza[0] == comida[0] && cabeza[1] == comida[1]) {
                if (serpiente.size() > 1) {
                    // Eliminar último segmento
                    serpiente.remove(serpiente.size() - 1);
                    
                    // Eliminar comida
                    iterMalo.remove();
                    dibujarComidaMala();
                    
                    // 50% probabilidad de nueva comida mala
                    if (Math.random() < 0.5) {
                        generarComidaMala();
                    }
                } else {
                    perderVida();
                    return;
                }
                break;
            }
        }
    }
    
    private void perderVida() {
        vidas--;
        
        if (vidas <= 0) {
            gameOver();
        } else {
            // REINICIAR SERPIENTE
            int startX = ANCHO_CELDAS / 2;
            int startY = ALTO_CELDAS / 2;
            
            serpiente.clear();
            serpiente.add(new int[]{startX, startY});
            serpiente.add(new int[]{startX - 1, startY});
            
            dirX = 1;
            dirY = 0;
            velocidad = 0.12;
            
            dibujarSerpiente();
        }
    }
    
    private void gameOver() {
        juegoActivo = false;
        
        if (bucleJuego != null) {
            bucleJuego.stop();
        }
        
        etiquetaModo.setText("GAME OVER - Puntos: " + puntuacion);
        etiquetaModo.setTextFill(Color.RED);
    }
    
    private void actualizarUI() {
        etiquetaPuntuacion.setText("Puntos: " + puntuacion);
        etiquetaLongitud.setText("Longitud: " + serpiente.size());
        etiquetaEstado.setText("Vidas: " + vidas + " | Vel: " + String.format("%.2f", 1/velocidad) + 
                              " | Manzanas: " + comidaBuena.size());
    }
    
    private void togglePausa() {
        pausado = !pausado;
        botonPausa.setText(pausado ? "Continuar" : "Pausa");
        
        if (!pausado) {
            panelJuego.requestFocus();
        }
    }
    
    private void volverMenu() {
        try {
            if (bucleJuego != null) {
                bucleJuego.stop();
            }
            
            Parent raiz = FXMLLoader.load(getClass().getResource("VistaInicio.fxml"));
            Stage escenario = (Stage) panelJuego.getScene().getWindow();
            escenario.setScene(new Scene(raiz, 800, 600));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}