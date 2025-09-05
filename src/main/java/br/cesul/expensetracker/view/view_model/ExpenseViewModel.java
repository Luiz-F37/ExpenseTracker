package br.cesul.expensetracker.view.view_model;
// Fica responsavel apenas pela regra de negocio

import br.cesul.expensetracker.model.Expense;
import br.cesul.expensetracker.repository.ExpenseRepository;
import javafx.application.Platform;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.time.LocalDate;

// Esta é a camada VIEWMODEL
// Não conhece as classe de UI (TextFild, Botoes...)
// Pode entre a lógica de dominio e a interface
// Mantemos só as "propriedades" -> view fara binding nelas
// 0 menções de controles de JavaFX
// Poderá ser testado em JUnit sem testar UI
public class ExpenseViewModel {
    // 1 Setar as propriedades que a view vai "amarrar" nos componentes de entrada

    // TextFild de descrição
    private final StringProperty description = new SimpleStringProperty();

    // DoublePropety fornece eventos de get e set
    private final DoubleProperty amount = new SimpleDoubleProperty();
    private final ObjectProperty<LocalDate> date = new SimpleObjectProperty<>(LocalDate.now());

    // Coleção observável que abastecerá a TableView
    // ObservableList fornece eventod de add/remove, assim a tela vai saber o evento que esta acontecendo
    private final ObservableList<Expense> expenses = FXCollections.observableArrayList();

    // Porque não precisamos de Propeties para as colunas da tabela.
    // Porque as colunas são campos obtidas através de valores da Tabela
    // Ou seja, o que "Atualiza" de fato, é a 'exepnses' não cada coluna;

    // O objetivo da coluna é so mostar os dados da Expense de uma determinada maneira
    // Qual é essa maneira? a que foi setada na view com o setCellVallueFacutory.
    // As colunas não são propriedades independentes

    // Esse campo é uma propriedade CALCULADA
    private final DoubleBinding total = new DoubleBinding() {
        { bind(expenses);} // Recalcula se a lista mudar
        @Override
        protected double computeValue() {
            return expenses.stream().mapToDouble(Expense::getAmount).sum();
        }
    };

    private final ExpenseRepository repo = new ExpenseRepository();

    // Contrutor - Carregar os dados e configurar os observadores
    public ExpenseViewModel(){
        // Puxar os intens existente e colocar na lista observavel
        expenses.addAll(repo.findAll());

        // Listener: Sincronizar a conversa entre lista e banco
        // Sem que a view "Saiba"
        expenses.addListener((ListChangeListener<? super Expense>) chenge -> {
            // Processar cada bloco de modificação
            while(chenge.next()){ // enquanto o chenge tiver alteração (ter um proximo)...
                if(chenge.wasAdded()){
                    // Pega o que foi add (a lista atualizada) e persiste no banco
                    chenge.getAddedSubList().forEach(repo::insert);
                }
                if(chenge.wasRemoved()){
                    chenge.getRemoved().forEach(repo::insert);
                }
            }
        });
    }

    // Getters de propriedades paar permitir binding na view
    public StringProperty descriptionProperty() {return description;}
    public DoubleProperty amountPropety() {return amount;}
    public ObjectProperty<LocalDate> dateProperty() {return date;}
    public ObservableList<Expense> getExpenses() {return expenses;}
    public DoubleBinding totalProperty(){return total;}

    // Criar uma expense e adicionar na lista
    public void addExpense(){
        // Regra de validação
        if(description.get() == null || description.get().isBlank()) return;

        Expense exp = new Expense(date.get(), amount.get(), description.get());
        expenses.add(exp);
        clearInputs();
    }

    private void clearInputs(){
        // Platform.runLater : garante a execução na thread JavaFX
        Platform.runLater(() -> {
            description.set("");
            amount.set(0);
            date.set(LocalDate.now());
        });
    }

    public void deleteSelected(Expense e){
        if(e != null) expenses.remove(e);
    }
}
