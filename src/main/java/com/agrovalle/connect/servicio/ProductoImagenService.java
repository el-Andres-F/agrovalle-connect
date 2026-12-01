package com.agrovalle.connect.servicio;

import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoImagenService {

    private static final long TAMANO_MAXIMO = 5 * 1024 * 1024;

    private static final String URL_BASE = "/api/v1/productos/imagenes/";

    private final ProductoRepository productoRepository;

    private final Path directorio;

    public ProductoImagenService(ProductoRepository productoRepository,
            @Value("${agrovalle.uploads.directory:uploads/productos}") String directorio) {
        this.productoRepository = productoRepository;
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Transactional
    public Producto actualizarParaAdministrador(Long productoId, MultipartFile imagen) {
        Producto producto = buscarProducto(productoId);
        return guardarImagen(producto, imagen);
    }

    @Transactional
    public Producto actualizarParaVendedor(Long productoId, Long vendedorId, MultipartFile imagen) {
        Producto producto = buscarProducto(productoId);
        if (producto.getVendedor() == null || !vendedorId.equals(producto.getVendedor().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo puedes agregar imágenes a tus propios productos.");
        }
        return guardarImagen(producto, imagen);
    }

    public Resource obtener(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.matches("^[0-9a-f-]{36}\\.(jpg|png|webp)$")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
        }
        Path archivo = directorio.resolve(nombreArchivo).normalize();
        if (!archivo.startsWith(directorio) || !Files.isRegularFile(archivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
        }
        return new FileSystemResource(archivo);
    }

    public MediaType tipoContenido(String nombreArchivo) {
        if (nombreArchivo.endsWith(".jpg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (nombreArchivo.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (nombreArchivo.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
    }

    private Producto buscarProducto(Long productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }

    private Producto guardarImagen(Producto producto, MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen.");
        }
        if (imagen.getSize() > TAMANO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE,
                    "La imagen no puede superar los 5 MB.");
        }
        try {
            byte[] contenido = imagen.getBytes();
            String extension = extensionImagen(contenido);
            String nombreArchivo = UUID.randomUUID() + extension;
            Files.createDirectories(directorio);
            Files.write(directorio.resolve(nombreArchivo), contenido,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            producto.setImagenUrl(URL_BASE + nombreArchivo);
            return productoRepository.save(producto);
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la imagen.", error);
        }
    }

    private String extensionImagen(byte[] contenido) {
        if (empiezaCon(contenido, 0xff, 0xd8, 0xff)) {
            return ".jpg";
        }
        if (empiezaCon(contenido, 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)) {
            return ".png";
        }
        if (contenido.length >= 12
                && empiezaCon(contenido, 0x52, 0x49, 0x46, 0x46)
                && contenido[8] == 'W' && contenido[9] == 'E'
                && contenido[10] == 'B' && contenido[11] == 'P') {
            return ".webp";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La imagen debe ser JPG, PNG o WebP válida.");
    }

    private boolean empiezaCon(byte[] contenido, int... firma) {
        if (contenido.length < firma.length) {
            return false;
        }
        for (int indice = 0; indice < firma.length; indice++) {
            if ((contenido[indice] & 0xff) != firma[indice]) {
                return false;
            }
        }
        return true;
    }
}
