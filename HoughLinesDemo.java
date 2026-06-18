import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HoughLinesDemo {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Uso: java HoughLinesDemo <entrada.png> <salida.png>");
            return;
        }

        BufferedImage image = ImageIO.read(new File(args[0]));
        if (image == null) {
            throw new IllegalArgumentException("No se pudo leer la imagen de entrada.");
        }

        int width = image.getWidth();
        int height = image.getHeight();

        // paso 1: Detectar puntos de borde simples: píxeles oscuros
        List<Point> edgePoints = new ArrayList<>();
        int threshold = 120; // más bajo = exige píxeles más oscuros

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int gray = (r + g + b) / 3;
                if (gray < threshold) {
                    edgePoints.add(new Point(x, y));
                }
            }
        }

        if (edgePoints.isEmpty()) {
            System.out.println("No se detectaron bordes con el umbral indicado.");
            return;
        }

        // Paso 2: Parámetros de Hough
        int thetaSteps = 180;
        double thetaMin = -Math.PI / 2.0;
        double thetaMax = Math.PI / 2.0;
        double thetaStep = (thetaMax - thetaMin) / thetaSteps;

        int rhoMax = (int) Math.ceil(Math.hypot(width, height));
        int[][] accumulator = new int[thetaSteps][2 * rhoMax + 1];

        // Paso 3: Votación
        for (Point p : edgePoints) {
            for (int t = 0; t < thetaSteps; t++) {
                double theta = thetaMin + t * thetaStep;
                double rho = p.x * Math.cos(theta) + p.y * Math.sin(theta);
                int rhoIndex = (int) Math.round(rho) + rhoMax;
                if (rhoIndex >= 0 && rhoIndex < accumulator[t].length) {
                    accumulator[t][rhoIndex]++;
                }
            }
        }

        // paso 4: Buscar el máximo
        int bestVotes = 0;
        int bestThetaIndex = 0;
        int bestRhoIndex = 0;

        for (int t = 0; t < thetaSteps; t++) {
            for (int r = 0; r < accumulator[t].length; r++) {
                if (accumulator[t][r] > bestVotes) {
                    bestVotes = accumulator[t][r];
                    bestThetaIndex = t;
                    bestRhoIndex = r;
                }
            }
        }

        double bestTheta = thetaMin + bestThetaIndex * thetaStep;
        double bestRho = bestRhoIndex - rhoMax;

        System.out.printf("Recta detectada: rho = %.2f, theta = %.2f grados, votos = %d%n",
                bestRho, Math.toDegrees(bestTheta), bestVotes);

        // Paso 5: Dibujar la recta sobre una copia de la imagen
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = output.createGraphics();
        g2.drawImage(image, 0, 0, null);
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(2));

        drawLine(g2, width, height, bestRho, bestTheta);
        g2.dispose();

        ImageIO.write(output, "png", new File(args[1]));
        System.out.println("Imagen anotada guardada en: " + args[1]);
    }

    private static void drawLine(Graphics2D g2, int width, int height, double rho, double theta) {
        // Forma normal: x cos(theta) + y sin(theta) = rho
        // encuentra intersecciones con bordes de la imagen.
        List<Point> points = new ArrayList<>();

        // x = 0 -> y = rho / sin(theta)
        if (Math.abs(Math.sin(theta)) > 1e-9) {
            double y = rho / Math.sin(theta);
            if (y >= 0 && y < height) points.add(new Point(0, (int) Math.round(y)));
        }

        // x = width-1
        if (Math.abs(Math.sin(theta)) > 1e-9) {
            double y = (rho - (width - 1) * Math.cos(theta)) / Math.sin(theta);
            if (y >= 0 && y < height) points.add(new Point(width - 1, (int) Math.round(y)));
        }

        // y = 0 -> x = rho / cos(theta)
        if (Math.abs(Math.cos(theta)) > 1e-9) {
            double x = rho / Math.cos(theta);
            if (x >= 0 && x < width) points.add(new Point((int) Math.round(x), 0));
        }

        // y = height-1
        if (Math.abs(Math.cos(theta)) > 1e-9) {
            double x = (rho - (height - 1) * Math.sin(theta)) / Math.cos(theta);
            if (x >= 0 && x < width) points.add(new Point((int) Math.round(x), height - 1));
        }

        if (points.size() >= 2) {
            Point p1 = points.get(0);
            Point p2 = points.get(1);
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }
}