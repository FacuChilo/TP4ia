import java.awt.BasicStroke;
 import java.awt.Color;
 import java.awt.Graphics2D;
 import java.awt.image.BufferedImage;
 import java.io.File;
 import javax.imageio.ImageIO;

 public class HoughCirclesPrototype {

     public static void main(String[] args) throws Exception {
         if (args.length < 2) {
             System.out.println("Uso: java HoughCirclesPrototype <imagen_entrada> <radio>");
             return;
         }

         String inputPath = args[0];
         int radius = Integer.parseInt(args[1]);

         BufferedImage image = ImageIO.read(new File(inputPath));
         int width = image.getWidth();
         int height = image.getHeight();

         int[][] edges = new int[height][width];

         // Paso 1: binarización muy simple por umbral.
         // En un caso real convendría aplicar suavizado y detector de bordes.
         for (int y = 0; y < height; y++) {
             for (int x = 0; x < width; x++) {
                 int rgb = image.getRGB(x, y);
                 int r = (rgb >> 16) & 0xFF;
                 int g = (rgb >> 8) & 0xFF;
                 int b = rgb & 0xFF;
                 int gray = (r + g + b) / 3;
                 edges[y][x] = (gray < 120) ? 1 : 0; // píxeles oscuros como borde
             }
         }

         // Paso 2: acumulador 2D para centros posibles.
         int[][] accumulator = new int[height][width];

         // Paso 3: votación. Cada punto de borde propone centros a distancia R.
         // Se discretiza el ángulo para recorrer la circunferencia.
         for (int y = 0; y < height; y++) {
             for (int x = 0; x < width; x++) {
                 if (edges[y][x] == 0) continue;

                 for (int t = 0; t < 360; t += 2) {
                     double theta = Math.toRadians(t);
                     int cx = (int) Math.round(x - radius * Math.cos(theta));
                     int cy = (int) Math.round(y - radius * Math.sin(theta));

                     if (cx >= 0 && cx < width && cy >= 0 && cy < height) {
                         accumulator[cy][cx]++;
                     }
                 }
             }
         }

         // Paso 4: búsqueda del máximo.
         int bestX = 0, bestY = 0, bestVotes = 0;
         for (int y = 0; y < height; y++) {
             for (int x = 0; x < width; x++) {
                 if (accumulator[y][x] > bestVotes) {
                     bestVotes = accumulator[y][x];
                     bestX = x;
                     bestY = y;
                 }
             }
         }

         System.out.println("Centro estimado: (" + bestX + ", " + bestY + ")");
         System.out.println("Votos máximos: " + bestVotes);

         // Paso 5: visualización del resultado.
         BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
         Graphics2D g2 = output.createGraphics();
         g2.drawImage(image, 0, 0, null);
         g2.setColor(Color.RED);
         g2.setStroke(new BasicStroke(2));
         g2.drawOval(bestX - radius, bestY - radius, radius * 2, radius * 2);
         g2.fillOval(bestX - 3, bestY - 3, 6, 6);
         g2.dispose();

         ImageIO.write(output, "png", new File("resultado_hough_circulos.png"));
     }
 }