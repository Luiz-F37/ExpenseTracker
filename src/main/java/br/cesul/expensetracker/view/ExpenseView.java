package br.cesul.expensetracker.view;

import br.cesul.expensetracker.model.Expense;
import br.cesul.expensetracker.view.view_model.ExpenseViewModel;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.converter.NumberStringConverter;

import java.time.LocalDate;

// "Controller" vinculado ao FXML
// Faz APENAS a cola entre componentes da tabela ea ViewModel
// aqui não se implementa regras de negócio
public class ExpenseView {
    @FXML private TextField descriptionFild;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private Button addButton;
    @FXML private TableView<Expense> expenseTable;
    @FXML private TableColumn<Expense, LocalDate> dateCol;
    @FXML private TableColumn<Expense, String> descCol;
    @FXML private TableColumn<Expense, Number> amountCol;
    @FXML private Button deleteButton;
    @FXML private Label totalLabel;

    private final ExpenseViewModel vm = new ExpenseViewModel();

    // Metodo chamado atomaticamente pelo FXMLloder logo
    // q o app sobe
    @FXML
    private void initialize(){
        // Bindings de entrada
        // Campo de descrição -> StringProperty
        descriptionFild.textProperty().bindBidirectional(vm.descriptionProperty());

        TextFormatter<Number> amountFormatter = new TextFormatter<>(new NumberStringConverter());
        amountField.setTextFormatter(amountFormatter);

        // Fazer um binding bidirecional entre o NumberProperty(VM)
        // e o valuePropety (formatter)
        Bindings.bindBidirectional(vm.amountPropety(), amountFormatter.valueProperty());

        // Binding do DatePicker
        datePicker.valueProperty().bindBidirectional(vm.dateProperty());

        // Configuração da tabela
        // Dizer qual getter do expense abastece cada coluna
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        // Ligar a lista observavel do ViewModel direto a tableview (popular os dados)
        expenseTable.setItems(vm.getExpenses());

        // Mostrar a label formatada com o valor total (Atualizar sozinho)
        totalLabel.textProperty().bind(vm.totalProperty().asString("Total: R$ %.2f"));

        addButton.setOnAction(e -> vm.addExpense());
        deleteButton.setOnAction(e -> vm.deleteSelected(
                expenseTable.getSelectionModel().getSelectedItem()
        ));

    }
}
