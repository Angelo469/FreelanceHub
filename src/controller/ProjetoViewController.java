package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.util.StringConverter;
import model.Freelancer;
import model.Projeto;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ProjetoViewController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final FreelancerController freelancerController = new FreelancerController();
    private final ProjetoController controller = new ProjetoController();
    private Integer idEmEdicao = null;

    @FXML private TextField nomeField;
    @FXML private TextField clienteField;
    @FXML private DatePicker prazoField;
    @FXML private TextField valorField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private ComboBox<Freelancer> freelancerCombo;
    @FXML private TableView<Projeto> tabelaProjeto;
    @FXML private TableColumn<Projeto, String> colId;
    @FXML private TableColumn<Projeto, String> colNome;
    @FXML private TableColumn<Projeto, String> colCliente;
    @FXML private TableColumn<Projeto, String> colPrazo;
    @FXML private TableColumn<Projeto, String> colValor;
    @FXML private TableColumn<Projeto, String> colStatus;

    @FXML
    public void initialize() {
        statusCombo.getItems().addAll("EM_ANDAMENTO", "CONCLUIDO", "ATRASADO");
        configurarDatePicker();

        try {
            freelancerCombo.getItems().setAll(freelancerController.listarTodos());
            freelancerCombo.setConverter(new StringConverter<>() {
                @Override
                public String toString(Freelancer freelancer) {
                    return freelancer != null ? freelancer.getNome() : "";
                }

                @Override
                public Freelancer fromString(String string) {
                    return null;
                }
            });
        } catch (SQLException e) {
            mostrarAlerta("Erro ao carregar freelancers", "Nao foi possivel carregar a lista de freelancers: " + e.getMessage());
        }

        configurarColunas();
        carregarTabela();

        tabelaProjeto.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            if (novo != null) {
                idEmEdicao = novo.getId();
                nomeField.setText(novo.getNome());
                clienteField.setText(novo.getCliente());
                prazoField.setValue(novo.getPrazo());
                valorField.setText(String.format("%.2f", novo.getValorDolar()));
                statusCombo.setValue(novo.getStatus().name());

                if (novo.getFreelancerId() != 0) {
                    freelancerCombo.getItems().stream()
                            .filter(f -> f.getId() == novo.getFreelancerId())
                            .findFirst()
                            .ifPresent(freelancerCombo::setValue);
                } else {
                    freelancerCombo.setValue(null);
                }
            }
        });

        tabelaProjeto.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) limpar();
        });
    }

    private void configurarDatePicker() {
        prazoField.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? FORMATO_DATA.format(date) : "";
            }

            @Override
            public LocalDate fromString(String value) {
                if (value == null || value.isBlank()) return null;
                try {
                    return LocalDate.parse(value.trim(), FORMATO_DATA);
                } catch (DateTimeParseException e) {
                    mostrarAlerta("Data invalida", "Use o formato dd/MM/aaaa (ex: 31/12/2026).");
                    return null;
                }
            }
        });
    }

    private void configurarColunas() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colNome.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNome()));
        colCliente.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCliente()));
        colPrazo.setCellValueFactory(d -> {
            LocalDate prazo = d.getValue().getPrazo();
            return new javafx.beans.property.SimpleStringProperty(prazo != null ? FORMATO_DATA.format(prazo) : "");
        });
        colValor.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("US$ %.2f", d.getValue().getValorDolar())));
        colStatus.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(formatarStatus(d.getValue().getStatus())));
    }

    private String formatarStatus(Projeto.Status status) {
        return switch (status) {
            case EM_ANDAMENTO -> "Em andamento";
            case CONCLUIDO -> "Concluido";
            case ATRASADO -> "Atrasado";
        };
    }

    @FXML
    public void cadastrar() {
        if (idEmEdicao != null) {
            mostrarAlerta("Em edicao", "Clique em Atualizar ou em Limpar para cadastrar um novo projeto.");
            return;
        }
        if (!validarCampos()) return;

        try {
            Freelancer f = freelancerCombo.getValue();
            int freelancerId = (f != null) ? f.getId() : 0;

            controller.cadastrar(
                    nomeField.getText().trim(),
                    clienteField.getText().trim(),
                    prazoField.getValue(),
                    Double.parseDouble(valorField.getText().trim().replace(",", ".")),
                    Projeto.Status.valueOf(statusCombo.getValue()),
                    freelancerId
            );
            carregarTabela();
            limpar();
            mostrarSucesso("Projeto cadastrado com sucesso!");
        } catch (SQLException e) {
            mostrarAlerta("Erro no banco", "Nao foi possivel cadastrar: " + e.getMessage());
        }
    }

    @FXML
    public void atualizar() {
        if (idEmEdicao == null) {
            mostrarAlerta("Nenhum projeto", "Selecione um projeto na tabela para atualizar.");
            return;
        }
        if (!validarCampos()) return;

        try {
            Freelancer f = freelancerCombo.getValue();
            int freelancerId = (f != null) ? f.getId() : 0;

            controller.atualizar(new Projeto(
                    idEmEdicao,
                    nomeField.getText().trim(),
                    clienteField.getText().trim(),
                    prazoField.getValue(),
                    Double.parseDouble(valorField.getText().trim().replace(",", ".")),
                    Projeto.Status.valueOf(statusCombo.getValue()),
                    freelancerId
            ));
            carregarTabela();
            limpar();
            mostrarSucesso("Projeto atualizado com sucesso!");
        } catch (SQLException e) {
            mostrarAlerta("Erro no banco", "Nao foi possivel atualizar: " + e.getMessage());
        }
    }

    @FXML
    public void deletar() {
        if (idEmEdicao == null) {
            mostrarAlerta("Nenhum projeto", "Selecione um projeto na tabela para deletar.");
            return;
        }

        try {
            controller.deletar(idEmEdicao);
            carregarTabela();
            limpar();
            mostrarSucesso("Projeto deletado com sucesso!");
        } catch (SQLException e) {
            mostrarAlerta("Erro no banco", "Nao foi possivel deletar: " + e.getMessage());
        }
    }

    @FXML
    public void limpar() {
        idEmEdicao = null;
        tabelaProjeto.getSelectionModel().clearSelection();
        nomeField.clear();
        clienteField.clear();
        prazoField.setValue(null);
        valorField.clear();
        statusCombo.setValue(null);
        freelancerCombo.setValue(null);
    }

    private void carregarTabela() {
        try {
            tabelaProjeto.getItems().setAll(controller.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta("Erro de conexao", "Nao foi possivel conectar ao MySQL.\n\nDetalhe: " + e.getMessage());
        }
    }

    private boolean validarCampos() {
        if (nomeField.getText().trim().isEmpty()
                || clienteField.getText().trim().isEmpty()
                || prazoField.getValue() == null
                || valorField.getText().trim().isEmpty()
                || statusCombo.getValue() == null
                || freelancerCombo.getValue() == null) {
            mostrarAlerta("Campos vazios", "Preencha todos os campos, incluindo o prazo, o status e o freelancer responsavel!");
            return false;
        }

        try {
            Double.parseDouble(valorField.getText().trim().replace(",", "."));
            return true;
        } catch (NumberFormatException e) {
            mostrarAlerta("Valor invalido", "Digite apenas numeros no valor (USD)!");
            return false;
        }
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarSucesso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sucesso");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}