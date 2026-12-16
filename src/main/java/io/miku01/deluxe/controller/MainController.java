package io.miku01.deluxe.controller;

import io.miku01.deluxe.exception.PersistenciaException;
import io.miku01.deluxe.exception.ValidacionException;
import io.miku01.deluxe.model.EstadoProducto;
import io.miku01.deluxe.model.FiguraMiku;
import io.miku01.deluxe.model.MerchandisingMiku;
import io.miku01.deluxe.model.ProductoMiku;
import io.miku01.deluxe.model.Proveedor;
import io.miku01.deluxe.persistence.DirectorioDatos;
import io.miku01.deluxe.repository.ProductoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/** Controlador de la tienda. No contiene SQL: todo pasa por el ProductoRepository. */
public class MainController {

    @FunctionalInterface
    private interface Accion {
        void ejecutar();
    }

    private static final String CARPETA_IMAGENES = "imagenes_productos";
    private static final int ANCHO_TARJETA_IMG = 214;
    private static final int ALTO_TARJETA_IMG = 150;

    // Cabecera
    @FXML private Label lblTotalItems;
    @FXML private Label lblValorCatalogo;
    @FXML private Label lblMensaje;

    // Formulario
    @FXML private ToggleButton tglFigura;
    @FXML private ToggleButton tglMerch;
    @FXML private Label lblAyudaTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtLinea;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtStock;
    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private VBox boxFigura;
    @FXML private ComboBox<String> cmbEscala;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private VBox boxMerch;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private TextField txtVariante;
    @FXML private ImageView imgPreview;
    @FXML private Label lblRuta;
    @FXML private Button btnSeleccionarImagen;
    @FXML private Button btnGuardar;
    @FXML private Button btnNuevo;

    // Catálogo
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblResultados;
    @FXML private FlowPane flowCatalogo;
    @FXML private ScrollPane scrollCatalogo;
    @FXML private ToggleButton btnVistaTienda;
    @FXML private ToggleButton btnVistaTabla;
    @FXML private TableView<ProductoMiku> tblProductos;
    @FXML private TableColumn<ProductoMiku, String> colCodigo;
    @FXML private TableColumn<ProductoMiku, String> colTipo;
    @FXML private TableColumn<ProductoMiku, String> colNombre;
    @FXML private TableColumn<ProductoMiku, String> colProveedor;
    @FXML private TableColumn<ProductoMiku, String> colEstado;
    @FXML private TableColumn<ProductoMiku, String> colValor;
    @FXML private TableColumn<ProductoMiku, String> colStock;

    // Detalle
    @FXML private Label lblDetSeleccion;
    @FXML private ImageView imgDetalle;
    @FXML private Label lblDetSinImagen;
    @FXML private Label lblDetCodigo;
    @FXML private Label lblDetNombre;
    @FXML private Label lblDetTipo;
    @FXML private Label lblDetAtributos;
    @FXML private Label lblDetProveedor;
    @FXML private Label lblDetPrecio;
    @FXML private Label lblDetOferta;
    @FXML private Label lblDetStock;
    @FXML private Label lblDetEstado;
    @FXML private Label lblDetBaja;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnVenta;
    @FXML private Button btnOferta;
    @FXML private Button btnBaja;
    @FXML private Button btnEliminar;
    @FXML private ComboBox<EstadoProducto> cmbEstadoManual;
    @FXML private Button btnEstadoManual;

    private final ProductoRepository repo = ProductoRepository.crearSqlite();
    private final ObservableList<ProductoMiku> datos = FXCollections.observableArrayList();
    private FilteredList<ProductoMiku> filtrados;
    private final NumberFormat formatoClp = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));
    private final ToggleGroup grupoTipo = new ToggleGroup();
    private final ToggleGroup grupoVista = new ToggleGroup();

    /** Producto que se está editando, o null si el formulario es para un alta nueva. */
    private ProductoMiku enEdicion;
    /** Producto seleccionado en el catálogo. */
    private ProductoMiku seleccionado;
    private String rutaImagenActual = "";

    @FXML
    public void initialize() {
        formatoClp.setMaximumFractionDigits(0);

        tglFigura.setToggleGroup(grupoTipo);
        tglMerch.setToggleGroup(grupoTipo);
        grupoTipo.selectedToggleProperty().addListener((obs, anterior, nuevo) -> onTipoCambiado());

        cmbEscala.setItems(FXCollections.observableArrayList(FiguraMiku.ESCALAS));
        cmbMaterial.setItems(FXCollections.observableArrayList(FiguraMiku.MATERIALES));
        cmbCategoria.setItems(FXCollections.observableArrayList(MerchandisingMiku.CATEGORIAS));
        cmbEstadoManual.setItems(FXCollections.observableArrayList(EstadoProducto.values()));
        actualizarCamposPorTipo(null);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", "Figura", "Merchandising", "En oferta", "Fuera de stock", "Dados de baja"));
        cmbFiltroTipo.setValue("Todos");

        filtrados = new FilteredList<>(datos, p -> true);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());

        configurarTabla();
        btnVistaTienda.setToggleGroup(grupoVista);
        btnVistaTabla.setToggleGroup(grupoVista);
        grupoVista.selectedToggleProperty().addListener((obs, anterior, nuevo) -> cambiarVista());

        ejecutarSeguro(() -> {
            cmbProveedor.setItems(FXCollections.observableArrayList(repo.listarProveedores()));
            recargar();
        });
        setMensaje("Listo. Elige el tipo de producto para empezar.", false);
    }

    // ---------------------------------------------------------------- Vista tabla

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isActivo() ? c.getValue().getEstado().getEtiqueta() : "Dado de baja"));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatoClp.format(c.getValue().getPrecioConOferta())));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));

        tblProductos.setItems(filtrados);
        tblProductos.setRowFactory(tabla -> new TableRow<ProductoMiku>() {
            @Override
            protected void updateItem(ProductoMiku item, boolean vacio) {
                super.updateItem(item, vacio);
                getStyleClass().removeIf(clase -> clase.startsWith("estado-"));
                if (!vacio && item != null) {
                    getStyleClass().add(claseEstado(item.getEstado()));
                }
            }
        });
        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null && nuevo != seleccionado) {
                seleccionarProducto(nuevo);
            }
        });
    }

    private void cambiarVista() {
        boolean tabla = btnVistaTabla.isSelected();
        scrollCatalogo.setVisible(!tabla);
        scrollCatalogo.setManaged(!tabla);
        tblProductos.setVisible(tabla);
        tblProductos.setManaged(tabla);
    }

    // ---------------------------------------------------------------- Proveedores

    /** Diálogo para registrar un proveedor nuevo y dejarlo seleccionado en el formulario. */
    @FXML
    private void onNuevoProveedor() {
        ejecutarSeguro(() -> {
            TextField tNombre = new TextField();
            TextField tPais = new TextField();
            TextField tContacto = new TextField();
            tNombre.setPromptText("Ej: Good Smile Company");
            tPais.setPromptText("Ej: Japón");
            tContacto.setPromptText("Correo o teléfono (opcional)");

            GridPane rejilla = new GridPane();
            rejilla.setHgap(10);
            rejilla.setVgap(10);
            rejilla.addRow(0, new Label("Nombre"), tNombre);
            rejilla.addRow(1, new Label("País"), tPais);
            rejilla.addRow(2, new Label("Contacto"), tContacto);

            Dialog<ButtonType> dialogo = new Dialog<>();
            dialogo.setTitle("Nuevo proveedor");
            dialogo.setHeaderText("Registrar un proveedor");
            dialogo.getDialogPane().setContent(rejilla);
            dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialogo.initOwner(ventana());
            Optional<ButtonType> respuesta = dialogo.showAndWait();
            if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
                return;
            }

            String contacto = tContacto.getText() == null || tContacto.getText().isBlank()
                    ? "Sin contacto registrado" : tContacto.getText();
            Proveedor nuevo = repo.registrarProveedor(tNombre.getText(), tPais.getText(), contacto);
            cmbProveedor.setItems(FXCollections.observableArrayList(repo.listarProveedores()));
            cmbProveedor.setValue(nuevo);
            setMensaje("Proveedor " + nuevo.getNombre() + " registrado.", false);
        });
    }

    // ---------------------------------------------------------------- Formulario

    /** Al elegir el tipo, se genera el código automáticamente y se habilitan sus campos. */
    private void onTipoCambiado() {
        String tipo = tipoSeleccionado();
        actualizarCamposPorTipo(tipo);
        if (enEdicion != null) {
            return;
        }
        if (tipo == null) {
            txtCodigo.clear();
            lblAyudaTipo.setText("Elige FIGURA o MERCHANDISING para generar el código.");
            return;
        }
        ejecutarSeguro(() -> {
            txtCodigo.setText(repo.siguienteCodigo(tipo));
            lblAyudaTipo.setText("Código generado automáticamente: " + txtCodigo.getText());
        });
    }

    @FXML
    private void onGuardar() {
        ejecutarSeguro(() -> {
            ProductoMiku producto = construirDesdeFormulario();
            if (enEdicion == null) {
                repo.registrar(producto);
                setMensaje("Producto " + producto.getCodigo() + " agregado a la tienda.", false);
            } else {
                repo.actualizar(producto);
                setMensaje("Producto " + producto.getCodigo() + " actualizado.", false);
            }
            String codigo = producto.getCodigo();
            limpiarFormulario();
            recargar();
            seleccionarPorCodigo(codigo);
        });
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        setMensaje("Formulario listo para un producto nuevo.", false);
    }

    @FXML
    private void onSeleccionarImagen() {
        ejecutarSeguro(() -> {
            String codigo = codigoActual();
            if (codigo.isEmpty()) {
                throw new ValidacionException("Primero elige el tipo de producto: así la imagen queda asociada a su código.");
            }
            FileChooser selector = new FileChooser();
            selector.setTitle("Seleccionar imagen de " + codigo);
            selector.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            File origen = selector.showOpenDialog(ventana());
            if (origen == null) {
                return;
            }
            rutaImagenActual = copiarImagen(origen, codigo);
            actualizarImagenFormulario();
            setMensaje("Imagen asignada a " + codigo + ".", false);
        });
    }

    /** Construye el producto desde el formulario. Las reglas de validación viven en el modelo. */
    private ProductoMiku construirDesdeFormulario() {
        String tipo = tipoSeleccionado();
        if (tipo == null) {
            throw new ValidacionException("Primero elige el tipo de producto: FIGURA o MERCHANDISING.");
        }
        String codigo = codigoActual();
        String nombre = txtNombre.getText();
        String linea = txtLinea.getText();
        double precio = leerDecimal(txtPrecioBase.getText(), "precio base");
        int stock = leerEntero(txtStock.getText(), "stock");
        Proveedor proveedor = cmbProveedor.getValue();
        EstadoProducto estado = enEdicion == null ? EstadoProducto.INGRESADO : enEdicion.getEstado();
        int oferta = enEdicion == null ? 0 : enEdicion.getPorcentajeOferta();
        boolean activo = enEdicion == null || enEdicion.isActivo();

        if ("Figura".equals(tipo)) {
            return new FiguraMiku(codigo, nombre, linea, precio, estado, proveedor, rutaImagenActual,
                    stock, oferta, activo, cmbEscala.getValue(), cmbMaterial.getValue());
        }
        return new MerchandisingMiku(codigo, nombre, linea, precio, estado, proveedor, rutaImagenActual,
                stock, oferta, activo, cmbCategoria.getValue(), txtVariante.getText());
    }

    private void limpiarFormulario() {
        enEdicion = null;
        grupoTipo.selectToggle(null);
        tglFigura.setDisable(false);
        tglMerch.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtLinea.clear();
        txtPrecioBase.clear();
        txtStock.clear();
        txtVariante.clear();
        cmbProveedor.setValue(null);
        cmbEscala.setValue(null);
        cmbMaterial.setValue(null);
        cmbCategoria.setValue(null);
        rutaImagenActual = "";
        actualizarImagenFormulario();
        btnGuardar.setText("Agregar producto");
        lblAyudaTipo.setText("Elige FIGURA o MERCHANDISING para generar el código.");
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esFigura = "Figura".equals(tipo);
        boolean esMerch = "Merchandising".equals(tipo);
        boxFigura.setDisable(!esFigura);
        boxFigura.setOpacity(esFigura ? 1.0 : 0.4);
        boxMerch.setDisable(!esMerch);
        boxMerch.setOpacity(esMerch ? 1.0 : 0.4);
    }

    private void actualizarImagenFormulario() {
        Image img = cargarImagen(rutaImagenActual, 130, 100);
        imgPreview.setImage(img);
        lblRuta.setText(rutaImagenActual.isBlank() ? "Sin imagen seleccionada" : new File(rutaImagenActual).getName());
    }

    private String tipoSeleccionado() {
        if (tglFigura.isSelected()) {
            return "Figura";
        }
        if (tglMerch.isSelected()) {
            return "Merchandising";
        }
        return null;
    }

    /** Código que se está usando: el del producto en edición o el generado para el alta. */
    private String codigoActual() {
        return enEdicion != null ? enEdicion.getCodigo() : txtCodigo.getText().trim();
    }

    // ---------------------------------------------------------------- Catálogo

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        String filtro = cmbFiltroTipo.getValue() == null ? "Todos" : cmbFiltroTipo.getValue();

        filtrados.setPredicate(p -> {
            if (!cumpleFiltro(p, filtro)) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return p.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || p.getNombre().toLowerCase(Locale.ROOT).contains(texto)
                    || p.getProveedor().getNombre().toLowerCase(Locale.ROOT).contains(texto);
        });
        renderizarCatalogo();
    }

    private static boolean cumpleFiltro(ProductoMiku p, String filtro) {
        return switch (filtro) {
            case "Figura" -> p.isActivo() && "Figura".equals(p.getTipo());
            case "Merchandising" -> p.isActivo() && "Merchandising".equals(p.getTipo());
            case "En oferta" -> p.isActivo() && p.isEnOferta();
            case "Fuera de stock" -> p.isActivo() && p.isFueraDeStock();
            case "Dados de baja" -> !p.isActivo();
            default -> p.isActivo();
        };
    }

    private void renderizarCatalogo() {
        flowCatalogo.getChildren().clear();
        for (ProductoMiku p : filtrados) {
            flowCatalogo.getChildren().add(crearTarjeta(p));
        }
        if (filtrados.isEmpty()) {
            Label vacio = new Label("No hay productos con este filtro.");
            vacio.setStyle("-fx-text-fill: #7a9aa3;");
            flowCatalogo.getChildren().add(vacio);
        }
        lblResultados.setText(filtrados.size() + " producto(s) mostrado(s)");
        tblProductos.refresh();
        if (seleccionado != null) {
            tblProductos.getSelectionModel().select(seleccionado);
        } else {
            tblProductos.getSelectionModel().clearSelection();
        }
    }

    /** Tarjeta estilo tienda: imagen, nombre, precio, oferta y estados. */
    private VBox crearTarjeta(ProductoMiku p) {
        VBox tarjeta = new VBox(6);
        tarjeta.getStyleClass().add("tarjeta");
        if (seleccionado != null && seleccionado.getCodigo().equals(p.getCodigo())) {
            tarjeta.getStyleClass().add("tarjeta-seleccionada");
        }
        tarjeta.setPrefWidth(ANCHO_TARJETA_IMG + 24);
        tarjeta.setCursor(Cursor.HAND);

        StackPane imagen = new StackPane();
        imagen.setPrefSize(ANCHO_TARJETA_IMG, ALTO_TARJETA_IMG);
        imagen.getStyleClass().add("imagen-caja");
        Image img = cargarImagen(p.getRutaImagen(), ANCHO_TARJETA_IMG, ALTO_TARJETA_IMG);
        if (img != null) {
            ImageView vista = new ImageView(img);
            vista.setFitWidth(ANCHO_TARJETA_IMG);
            vista.setFitHeight(ALTO_TARJETA_IMG);
            vista.setPreserveRatio(true);
            imagen.getChildren().add(vista);
        } else {
            Label sinImagen = new Label("SIN IMAGEN");
            sinImagen.getStyleClass().add("imagen-vacia");
            imagen.getChildren().add(sinImagen);
        }

        Label nombre = new Label(p.getNombre());
        nombre.getStyleClass().add("tarjeta-nombre");
        nombre.setWrapText(true);
        Label codigo = new Label(p.getCodigo() + " · " + p.getTipo());
        codigo.getStyleClass().add("tarjeta-codigo");

        HBox precios = new HBox(8);
        precios.setAlignment(Pos.CENTER_LEFT);
        if (p.isEnOferta()) {
            Label tachado = new Label(formatoClp.format(p.calcularPrecioFinal()));
            tachado.getStyleClass().add("tarjeta-precio-tachado");
            Label precioOferta = new Label(formatoClp.format(p.getPrecioConOferta()));
            precioOferta.getStyleClass().add("tarjeta-precio");
            Label badge = new Label("-" + p.getPorcentajeOferta() + "%");
            badge.getStyleClass().addAll("badge", "badge-oferta");
            precios.getChildren().addAll(precioOferta, tachado, badge);
        } else {
            Label precio = new Label(formatoClp.format(p.calcularPrecioFinal()));
            precio.getStyleClass().add("tarjeta-precio");
            precios.getChildren().add(precio);
        }

        HBox estados = new HBox(6);
        Label estado = new Label(p.getEstado().getEtiqueta());
        estado.getStyleClass().addAll("badge", "estado-badge", claseEstado(p.getEstado()));
        estados.getChildren().add(estado);
        if (p.isFueraDeStock()) {
            Label agotado = new Label("FUERA DE STOCK");
            agotado.getStyleClass().addAll("badge", "badge-agotado");
            estados.getChildren().add(agotado);
        }
        if (!p.isActivo()) {
            Label baja = new Label("DADO DE BAJA");
            baja.getStyleClass().addAll("badge", "badge-baja");
            estados.getChildren().add(baja);
        }

        tarjeta.getChildren().addAll(imagen, nombre, codigo, precios, estados);
        tarjeta.setOnMouseClicked(e -> seleccionarProducto(p));
        return tarjeta;
    }

    private void seleccionarProducto(ProductoMiku p) {
        seleccionado = p;
        renderizarCatalogo();
        actualizarDetalle();
    }

    private void seleccionarPorCodigo(String codigo) {
        for (ProductoMiku p : datos) {
            if (p.getCodigo().equals(codigo)) {
                seleccionarProducto(p);
                return;
            }
        }
    }

    // ---------------------------------------------------------------- Detalle

    private void actualizarDetalle() {
        boolean hay = seleccionado != null;
        lblDetSeleccion.setVisible(!hay);
        lblDetSeleccion.setManaged(!hay);
        for (Button b : new Button[]{btnEditar, btnAvanzar, btnVenta, btnOferta, btnBaja, btnEliminar, btnEstadoManual}) {
            b.setDisable(!hay);
        }
        cmbEstadoManual.setDisable(!hay);
        if (!hay) {
            imgDetalle.setImage(null);
            lblDetSinImagen.setVisible(true);
            cmbEstadoManual.setValue(null);
            for (Label l : new Label[]{lblDetCodigo, lblDetNombre, lblDetTipo, lblDetAtributos, lblDetProveedor,
                    lblDetPrecio, lblDetOferta, lblDetStock, lblDetEstado, lblDetBaja}) {
                l.setText("");
            }
            return;
        }

        ProductoMiku p = seleccionado;
        Image img = cargarImagen(p.getRutaImagen(), 300, 250);
        imgDetalle.setImage(img);
        lblDetSinImagen.setVisible(img == null);

        lblDetCodigo.setText(p.getCodigo());
        lblDetNombre.setText(p.getNombre());
        lblDetTipo.setText("Tipo: " + p.getTipo() + " · Línea: " + p.getLinea());
        lblDetAtributos.setText(p.getResumenAtributos());
        lblDetProveedor.setText("Proveedor: " + p.getProveedor().getNombre() + " (" + p.getProveedor().getPais() + ")");
        lblDetPrecio.setText("Precio final: " + formatoClp.format(
                p.isEnOferta() ? p.getPrecioConOferta() : p.calcularPrecioFinal()));
        lblDetOferta.setText(p.isEnOferta()
                ? "Oferta activa: -" + p.getPorcentajeOferta() + "% (antes " + formatoClp.format(p.calcularPrecioFinal()) + ")"
                : "Sin oferta activa");
        lblDetStock.setText(p.isFueraDeStock()
                ? "FUERA DE STOCK (automático: no quedan unidades)"
                : "Stock: " + p.getStock() + " unidades");
        lblDetEstado.setText("Estado: " + p.getEstado().getEtiqueta());
        lblDetBaja.setText(p.isActivo()
                ? "Publicado en la tienda."
                : "DADO DE BAJA. El código se conserva en la base de datos.");

        cmbEstadoManual.setValue(p.getEstado());
        btnAvanzar.setDisable(!p.puedeAvanzarEstado());
        btnVenta.setDisable(p.isFueraDeStock() || !p.isActivo());
        btnOferta.setText(p.isEnOferta() ? "Cambiar o quitar oferta" : "Aplicar oferta");
        btnOferta.setDisable(!p.isActivo());
        btnBaja.setText(p.isActivo() ? "Dar de baja" : "Reactivar producto");
        btnEliminar.setDisable(p.isActivo());
    }

    @FXML
    private void onEditar() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            limpiarFormulario();
            enEdicion = sel;
            tglFigura.setDisable(true);
            tglMerch.setDisable(true);
            if (sel instanceof FiguraMiku) {
                tglFigura.setSelected(true);
            } else {
                tglMerch.setSelected(true);
            }
            txtCodigo.setText(sel.getCodigo());
            txtNombre.setText(sel.getNombre());
            txtLinea.setText(sel.getLinea());
            txtPrecioBase.setText(String.valueOf(sel.getPrecioBase()));
            txtStock.setText(String.valueOf(sel.getStock()));
            cmbProveedor.setValue(sel.getProveedor());
            if (sel instanceof FiguraMiku figura) {
                cmbEscala.setValue(figura.getEscala());
                cmbMaterial.setValue(figura.getMaterial());
            } else if (sel instanceof MerchandisingMiku merch) {
                cmbCategoria.setValue(merch.getCategoria());
                txtVariante.setText(merch.getVariante());
            }
            rutaImagenActual = sel.getRutaImagen();
            actualizarImagenFormulario();
            btnGuardar.setText("Guardar cambios");
            lblAyudaTipo.setText("Editando " + sel.getCodigo() + ". El código no se puede cambiar.");
            setMensaje("Editando " + sel.getCodigo() + ". Guarda para aplicar los cambios.", false);
        });
    }

    @FXML
    private void onAvanzarEstado() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            repo.avanzarEstado(sel);
            setMensaje(sel.getCodigo() + " ahora está en estado: " + sel.getEstado().getEtiqueta() + ".", false);
            recargar();
        });
    }

    /** Cambio manual de estado: útil para corregir o gestionar un producto cuando el avance automático no aplica. */
    @FXML
    private void onCambiarEstado() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            EstadoProducto nuevo = cmbEstadoManual.getValue();
            if (nuevo == null || nuevo == sel.getEstado()) {
                throw new ValidacionException("Elige un estado distinto al actual.");
            }
            repo.cambiarEstado(sel, nuevo);
            setMensaje(sel.getCodigo() + " ahora está en estado: " + nuevo.getEtiqueta() + ".", false);
            recargar();
        });
    }

    @FXML
    private void onRegistrarVenta() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            repo.registrarVenta(sel);
            if (sel.isFueraDeStock()) {
                setMensaje("Venta registrada. " + sel.getCodigo() + " quedó VENDIDO automáticamente (stock en 0).", false);
            } else {
                setMensaje("Venta registrada. Quedan " + sel.getStock() + " unidades de " + sel.getCodigo() + ".", false);
            }
            recargar();
        });
    }

    /** Aplica, cambia o quita la oferta de un producto ya publicado. */
    @FXML
    private void onOferta() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            TextInputDialog dialogo = new TextInputDialog(String.valueOf(sel.getPorcentajeOferta()));
            dialogo.setTitle("Oferta");
            dialogo.setHeaderText("Oferta para " + sel.getCodigo() + " · " + sel.getNombre());
            dialogo.setContentText("Descuento en %, de 1 a 90. Escribe 0 para quitar la oferta:");
            dialogo.initOwner(ventana());
            Optional<String> respuesta = dialogo.showAndWait();
            if (respuesta.isEmpty()) {
                return;
            }
            int porcentaje = leerEntero(respuesta.get(), "descuento");
            if (porcentaje == 0) {
                repo.quitarOferta(sel);
                setMensaje("Oferta quitada de " + sel.getCodigo() + ".", false);
            } else {
                repo.aplicarOferta(sel, porcentaje);
                setMensaje("Oferta de -" + porcentaje + "% aplicada a " + sel.getCodigo() + ".", false);
            }
            recargar();
        });
    }

    /** Dar de baja no borra el registro: el código (UID) se conserva. */
    @FXML
    private void onDarDeBaja() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            if (sel.isActivo()) {
                if (!confirmar("¿Dar de baja " + sel.getCodigo() + "?",
                        "Dejará de mostrarse en la tienda. Sus datos y su código se conservan y puedes reactivarlo cuando quieras.")) {
                    return;
                }
                repo.darDeBaja(sel);
                setMensaje(sel.getCodigo() + " dado de baja. Su código se conserva.", false);
            } else {
                repo.reactivar(sel);
                setMensaje(sel.getCodigo() + " reactivado y publicado otra vez.", false);
            }
            recargar();
        });
    }

    @FXML
    private void onEliminar() {
        ejecutarSeguro(() -> {
            ProductoMiku sel = seleccionado();
            if (!confirmar("¿Eliminar definitivamente " + sel.getCodigo() + "?",
                    "Esta acción borra el registro de la base de datos y no se puede deshacer. Si solo quieres ocultarlo, usa Dar de baja.")) {
                return;
            }
            repo.eliminar(sel);
            if (enEdicion != null && enEdicion.getCodigo().equals(sel.getCodigo())) {
                limpiarFormulario();
            }
            seleccionado = null;
            setMensaje("Producto " + sel.getCodigo() + " eliminado definitivamente.", false);
            recargar();
        });
    }

    // ---------------------------------------------------------------- Utilidades

    /** Vuelve a leer el catálogo desde la base de datos y mantiene la selección actual. */
    private void recargar() {
        String codigoSeleccionado = seleccionado == null ? null : seleccionado.getCodigo();
        datos.setAll(repo.listar());
        seleccionado = null;
        if (codigoSeleccionado != null) {
            for (ProductoMiku p : datos) {
                if (p.getCodigo().equals(codigoSeleccionado)) {
                    seleccionado = p;
                    break;
                }
            }
        }
        actualizarIndicadores();
        renderizarCatalogo();
        actualizarDetalle();
    }

    /** KPIs: productos publicados (no dados de baja ni vendidos) y el valor de su catálogo con ofertas. */
    private void actualizarIndicadores() {
        long activos = 0;
        double valor = 0;
        for (ProductoMiku p : datos) {
            if (p.isActivo() && p.getEstado() != EstadoProducto.VENDIDO) {
                activos++;
                valor += p.getPrecioConOferta();
            }
        }
        lblTotalItems.setText("Productos publicados: " + activos);
        lblValorCatalogo.setText("Valor del catálogo: " + formatoClp.format(valor));
    }

    private ProductoMiku seleccionado() {
        if (seleccionado == null) {
            throw new ValidacionException("Haz clic en un producto del catálogo primero.");
        }
        return seleccionado;
    }

    private String copiarImagen(File origen, String codigo) {
        String nombre = origen.getName();
        int punto = nombre.lastIndexOf('.');
        String extension = punto >= 0 ? nombre.substring(punto).toLowerCase(Locale.ROOT) : ".png";
        try {
            Path carpeta = DirectorioDatos.raiz().resolve(CARPETA_IMAGENES);
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(codigo + extension);
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            return Path.of(CARPETA_IMAGENES, codigo + extension).toString();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo copiar la imagen: " + e.getMessage(), e);
        }
    }

    private static Image cargarImagen(String ruta, double ancho, double alto) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        File archivo = DirectorioDatos.resolver(ruta).toFile();
        if (!archivo.exists()) {
            return null;
        }
        return new Image(archivo.toURI().toString(), ancho, alto, true, true);
    }

    private static double leerDecimal(String texto, String campo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new ValidacionException("Escribe el " + campo + ".");
        }
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El " + campo + " debe ser un número, por ejemplo 45000.");
        }
    }

    private static int leerEntero(String texto, String campo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new ValidacionException("Escribe el " + campo + ".");
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El " + campo + " debe ser un número entero.");
        }
    }

    private boolean confirmar(String titulo, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, detalle, ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText(titulo);
        alerta.initOwner(ventana());
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private Window ventana() {
        return flowCatalogo.getScene() == null ? null : flowCatalogo.getScene().getWindow();
    }

    private static String claseEstado(EstadoProducto estado) {
        return switch (estado) {
            case INGRESADO -> "estado-ingresado";
            case EN_EXHIBICION -> "estado-exhibicion";
            case DISPONIBLE -> "estado-disponible";
            case VENDIDO -> "estado-vendido";
        };
    }

    /**
     * Muestra cada error en una ventana emergente para que nunca pase desapercibido,
     * y lo repite en la barra inferior.
     */
    private void ejecutarSeguro(Accion accion) {
        try {
            accion.ejecutar();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError(e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrarError("Error inesperado: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        setMensaje(mensaje, true);
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setHeaderText("No se pudo completar la acción");
        alerta.initOwner(ventana());
        alerta.showAndWait();
    }

    private void setMensaje(String texto, boolean error) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        lblMensaje.getStyleClass().add(error ? "mensaje-error" : "mensaje-ok");
    }
}
