package com.ejemplo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.MultiFormatReader;

public class App {
    
    // Constantes para mensajes de salida
    private static final String USO = "Uso: java App <ruta-imagen>";
    private static final String ERROR_ARCHIVO = "Error: Archivo no encontrado: ";
    private static final String ERROR_QR = "No se encontró código QR en la imagen";
    private static final String ERROR_INESPERADO = "Error inesperado: ";
    
    public static void main(String[] args) {
        // Validar que se proporcionó un argumento
        if (args.length == 0) {
            System.out.println(USO);
            System.exit(1);
        }
        
        String rutaImagen = args[0];
        
        // Validar extensión del archivo antes de procesar
        if (!validarExtension(rutaImagen)) {
            System.out.println("Error: Extensión de archivo no soportada. Use: .png, .jpg, .jpeg o .bmp");
            System.exit(1);
        }
        
        try {
            File archivoImagen = new File(rutaImagen);
            
            // Validar que el archivo existe antes de procesar
            if (!archivoImagen.exists()) {
                System.out.println(ERROR_ARCHIVO + rutaImagen);
                System.exit(1);
            }
            
            // Llamar al método de decodificación
            String resultado = decodificarQR(archivoImagen);
            
            if (resultado != null) {
                System.out.println("Resultado: " + resultado);
            } else {
                System.out.println(ERROR_QR);
                System.exit(1);
            }
            
        } catch (Exception e) {
            System.out.println(ERROR_INESPERADO + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Valida que la extensión del archivo sea soportada
     */
    private static boolean validarExtension(String ruta) {
        String extension = ruta.toLowerCase();
        return extension.endsWith(".png") || 
               extension.endsWith(".jpg") || 
               extension.endsWith(".jpeg") || 
               extension.endsWith(".bmp");
    }
    
    /**
     * Decodifica un código QR desde una imagen usando ZXing
     * @param imagen Archivo de imagen que contiene el código QR
     * @return Texto decodificado del código QR o null si no se encuentra
     */
    private static String decodificarQR(File imagen) {
        try {
            // Paso 1: Cargar la imagen usando ImageIO
            // ImageIO lee el archivo de imagen y lo convierte a BufferedImage
            // que representa la imagen en memoria como una matriz de píxeles
            BufferedImage bufferedImage = ImageIO.read(imagen);
            
            // Validar que la imagen se pudo leer correctamente
            if (bufferedImage == null) {
                System.out.println("Advertencia: no se pudo leer la imagen");
                return null;
            }
            
            // Paso 2: Crear fuente de luminancia
            // BufferedImageLuminanceSource extrae los valores de luminancia (brillo)
            // de cada píxel de la imagen. ZXing trabaja con escalas de grises,
            // por lo que convierte la imagen a valores de 0 (negro) a 255 (blanco)
            BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
            
            // Paso 3: Crear bitmap binario
            // HybridBinarizer convierte la imagen de escala de grises a una matriz binaria
            // usando un algoritmo híbrido que adapta el umbral de binarización
            // según las condiciones locales de la imagen. Esto crea una matriz
            // donde cada píxel es negro (1) o blanco (0)
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            // Paso 4: Decodificar el código QR
            // MultiFormatReader puede detectar y decodificar múltiples formatos de códigos de barras
            // Intenta localizar el patrón del código QR (cuadrados de esquina, patrón de alineación)
            // y luego lee los datos modularizados. El proceso incluye:
            // - Detección de patrones de búsqueda (finder patterns)
            // - Corrección de perspectiva y distorsión
            // - Lectura de bits y aplicación de corrección de errores Reed-Solomon
            // - Decodificación final del texto
            Result result = new MultiFormatReader().decode(bitmap);
            
            // Retornar el texto decodificado junto con el tipo de código
            return result.getText() + " [" + result.getBarcodeFormat() + "]";
            
        } catch (NotFoundException e) {
            // Esta excepción se lanza cuando no se encuentra ningún código en la imagen
            return null;
        } catch (Exception e) {
            // Cualquier otro error durante el procesamiento
            System.out.println("Advertencia: error durante el procesamiento - " + e.getMessage());
            return null;
        }
    }
}
