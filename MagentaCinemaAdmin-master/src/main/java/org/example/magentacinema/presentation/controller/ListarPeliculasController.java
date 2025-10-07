/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.example.magentacinema.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.magentacinema.application.ObtenerTodasLasPeliculasUseCase;
import org.example.magentacinema.domain.entities.Pelicula;
import org.example.magentacinema.domain.services.PeliculaService;
import org.example.magentacinema.presentation.view.MagentaApplication;
import org.example.magentacinema.shared.utils.DependecyFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.example.magentacinema.domain.entities.Genero;

/**
 *
 * @author Kevin
 */
public class ListarPeliculasController implements Initializable{
    
    
    private ObtenerTodasLasPeliculasUseCase obtenerTodasLasPeliculasUseCase;
    
    //Tabla
    @FXML private Button btnVolver;
    @FXML private TableView<Pelicula> tablaResultados;
    @FXML private TableColumn<Pelicula, String> colTitulo;
    @FXML private TableColumn<Pelicula, String> colDirector;
    @FXML private TableColumn<Pelicula, Integer> colAnno;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, Integer> colDuracion;
    
    //Filtrado
    @FXML private TextField txtBusquedaGeneral;
    @FXML private ComboBox<Genero> cmbGeneroFiltro;
    @FXML private TextField txtAnnoMinimo;
    @FXML private TextField txtAnnoMaximo;
    @FXML private Button btnFiltrar;
    @FXML private Button btnLimpiarFiltros;
    
    // lista para  las películas cargadas
    private ObservableList<Pelicula> listaMaestraPeliculas; 
    private FilteredList<Pelicula> listaFiltrada; 
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
       
        PeliculaService peliculaService = DependecyFactory.createPeliculaService();
        this.obtenerTodasLasPeliculasUseCase = new ObtenerTodasLasPeliculasUseCase(peliculaService);
        
        listaMaestraPeliculas = FXCollections.observableArrayList();
        listaFiltrada = new FilteredList<>(listaMaestraPeliculas, p -> true); //para que inicie mostrando todo
        
        configurarTabla();
        configurarFiltros();
        cargarDatos();
    }
    
    private void configurarTabla() {
     
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colDirector.setCellValueFactory(new PropertyValueFactory<>("director"));
        colAnno.setCellValueFactory(new PropertyValueFactory<>("anno"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracion"));
        
        tablaResultados.setItems(listaFiltrada); 
    }
    
    private void configurarFiltros() {
        ObservableList<Genero> generos = FXCollections.observableArrayList(Genero.values());
        cmbGeneroFiltro.setItems(generos);
        
        txtAnnoMinimo.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtAnnoMinimo.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        txtAnnoMaximo.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtAnnoMaximo.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }    
    private void cargarDatos() {
        try {
            ObservableList<Pelicula> peliculasObtenidas = this.obtenerTodasLasPeliculasUseCase.ejecutar();
            listaMaestraPeliculas.clear();
            listaMaestraPeliculas.addAll(peliculasObtenidas);
            
            listaFiltrada.setPredicate(p -> true);
            tablaResultados.refresh();
        } catch (Exception e) {
            System.err.println("Error al cargar la cartelera: " + e.getMessage());
         
        }
    }
    
    @FXML
    protected void onFiltrar() {
        // leer valores de los filtros
        String busqueda = txtBusquedaGeneral.getText().toLowerCase();
        Genero generoSeleccionado = cmbGeneroFiltro.getValue();
        Integer annoMinimo = parseAnno(txtAnnoMinimo.getText());
        Integer annoMaximo = parseAnno(txtAnnoMaximo.getText());

        // define el filtrado
        Predicate<Pelicula> predicadoFiltro = pelicula -> {
            
            // Por Titulo o Director
            boolean matchBusqueda = busqueda.isEmpty() ||pelicula.getTitulo().toLowerCase().contains(busqueda) ||pelicula.getDirector().toLowerCase().contains(busqueda);

            // Por Genero
            boolean matchGenero = generoSeleccionado == null || pelicula.getGenero().equals(generoSeleccionado);

            // Por Año Mínimo
            boolean matchAnnoMin = annoMinimo == null || pelicula.getAnno() >= annoMinimo;

            // Por Año Máximo
            boolean matchAnnoMax = annoMaximo == null || pelicula.getAnno() <= annoMaximo;
            
            return matchBusqueda && matchGenero && matchAnnoMin && matchAnnoMax;
        };
        
        // aplicar a la lista filtrada
        listaFiltrada.setPredicate(predicadoFiltro);
        tablaResultados.refresh();
    }
    
    @FXML
    protected void onLimpiarFiltros() {
        txtBusquedaGeneral.clear();
        cmbGeneroFiltro.setValue(null);
        txtAnnoMinimo.clear();
        txtAnnoMaximo.clear();
        
        // resetea los filtros para mostrar todo
        listaFiltrada.setPredicate(p -> true); 
        tablaResultados.refresh();
    }    
    
    private Integer parseAnno(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            int anno = Integer.parseInt(text.trim());
            if (anno < 1000 || anno > 9999) return null;
            return anno;
        } catch (NumberFormatException e) {
            return null;
        }
    }    
    
    @FXML
    protected void onVolver() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(MagentaApplication.class.getResource("menu-principal.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) btnVolver.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Magenta Cinema");
        } catch (IOException e) {
            System.out.println("Error al cargar vista del menú principal");
        }
    }
}    

