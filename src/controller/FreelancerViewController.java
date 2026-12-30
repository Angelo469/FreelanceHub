package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import model.Freelancer;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class FreelancerViewController {

    private final FreelancerController controller = new FreelancerController();
    private Integer idEmEdicao = null;

    @FXML private TextField nomeField;
    @FXML private TextField especialidadeField;
    @FXML private TextField paisField;
    @FXML private TextField taxaField;

    @FXML private TableView<Freelancer> tabelaFreelancer;
    @FXML private TableColumn<Freelancer, String> colId;
    @FXML private TableColumn<Freelancer, String> colNome;
    @FXML private TableColumn<Freelancer, String> colEspecialidade;
    @FXML private TableColumn<Freelancer, String> colPais;
    @FXML private TableColumn<Freelancer, String> colTaxa;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colNome.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNome()));
        colEspecialidade.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEspecialidade()));
        colPais.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getPais()));
        colTaxa.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getTaxaPorHora())));

        carregarTabela();

        tabelaFreelancer.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            if (novo != null) {
                idEmEdicao = novo.getId();
                nomeField.setText(novo.getNome());
                especialidadeField.setText(novo.getEspecialidade());
                paisField.setText(novo.getPais());
                taxaField.setText(String.valueOf(novo.getTaxaPorHora()));
            }
        });

        tabelaFreelancer.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) limpar();
        });
    }

    @FXML
    public void cadastrar() throws SQLException {
        if (idEmEdicao != null) {
            alerta("Em edição", "Clique em Atualizar ou em Limpar para cadastrar um novo.");
            return;
        }
        if (!camposOk()) return;

        controller.cadastrar(
                nomeField.getText().trim(),
                especialidadeField.getText().trim(),
                paisField.getText().trim(),
                Double.parseDouble(taxaField.getText().trim())
        );
        carregarTabela();
        limpar();
    }

    @FXML
    public void atualizar() throws SQLException {
        if (idEmEdicao == null) {
            alerta("Nada selecionado", "Clique em alguém na tabela primeiro.");
            return;
        }
        if (!camposOk()) return;

        controller.atualizar(new Freelancer(
                idEmEdicao,
                nomeField.getText().trim(),
                especialidadeField.getText().trim(),
                paisField.getText().trim(),
                Double.parseDouble(taxaField.getText().trim())
        ));
        carregarTabela();
        limpar();
    }

    @FXML
    public void deletar() throws SQLException {
        if (idEmEdicao == null) return;
        controller.deletar(idEmEdicao);
        carregarTabela();
        limpar();
    }

    @FXML
    public void limpar() {
        idEmEdicao = null;
        tabelaFreelancer.getSelectionModel().clearSelection();
        nomeField.clear();
        especialidadeField.clear();
        paisField.clear();
        taxaField.clear();
    }

    private void carregarTabela() {
        try {
            tabelaFreelancer.getItems().setAll(controller.listarTodos());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean camposOk() {
        if (nomeField.getText().trim().isEmpty() || especialidadeField.getText().trim().isEmpty()
                || paisField.getText().trim().isEmpty() || taxaField.getText().trim().isEmpty()) {
            alerta("Campos vazios", "Preencha tudo.");
            return false;
        }
        try {
            Double.parseDouble(taxaField.getText().trim());
            return true;
        } catch (NumberFormatException e) {
            alerta("Taxa inválida", "Use só números.");
            return false;
        }
    }

    private void alerta(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    public void abrirProjetosView() throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/view/ProjetoView.fxml")));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Gerenciar Projetos");
        Scene scene = new Scene(root, 1100, 700);
        Espaco.aplicar(scene);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> carregarTabela());
        stage.show();
    }
}