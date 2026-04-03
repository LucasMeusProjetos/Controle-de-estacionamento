package com.sobral.agendaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.type.DateTime;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    public EditText placa;
    public EditText dataentrada;
    public EditText horaentrada;
    public EditText datasaida;
    public EditText horasaida;

    public String plac;
    public DateTime dataentrad;
    public DateTime datasaid;
    public DateTime horaentrad;
    public DateTime horasaid;


    public Registro registro;

    public Boolean resultadoVerificacao;
    private Date dat;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }//fim do método

    //Coletar os dados do formulário
    public void coletarDadosFormulario(View view){
        this.placa    = findViewById(R.id.idplaca);//Coletando o dado da tela e passando para a variável código
        this.dataentrada   = findViewById(R.id.iddataentrada);//Coletando o dado da tela e passando para a variável código
        this.datasaida      = findViewById(R.id.iddatasaida);//Coletando o dado da tela e passando para a variável código
        this.horaentrada = findViewById(R.id.idhoraentrada);//Coletando o dado da tela e passando para a variável código
        this.horasaida = findViewById(R.id.idhorasaida);

        this.resultadoVerificacao = this.verificarVazio(placa, dataentrada, datasaida, horaentrada, horasaida);//Verificando se os campos estão vazios
        if(this.resultadoVerificacao == true){
            this.preencherCampos();
        }else{
            this.plac    = this.placa.getText().toString();
            this.dataentrada = this..getDay().toDateTime();
            this.datasaida = this.datasaid.getDay().toString();
            this.horaentrada = this.horasaid.getDay().toDateTime();
            this.horasaida = this.horasaid.getDay().toDateTime();

        }//fim do if
    }//fim do coletarDados

    public Boolean verificarVazio(EditText placa, EditText dataentrada, EditText datasaida, EditText horaentrada, EditText horasaida){
        if(placa.getText().toString().isEmpty() ||
                dataentrada.getText().toString().isEmpty() ||
                datasaida.getText().toString().isEmpty() ||
                horaentrada.getText().toString().isEmpty() ||
                horasaida.getText().toString().isEmpty()
        ){
            return true;
        }//fim do if
        return false;
    }//fim do método

    //Método que envia a mensagem de campo em branco
    public void preencherCampos(){
        Toast.makeText(getApplicationContext(), "Preencha os Campos com Dados Válidos!", Toast.LENGTH_SHORT);
    }//fim do método

    public Boolean converterData(Date dataCampo){
        Date dataNova = new Date();//Instanciando a classe DATA
        //Realizar a conversão de EDITTEXT - Objeto para um dado tipo DATA
        SimpleDateFormat dataFormatada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());//defino o padrão de data que quero visualizar
        dataFormatada.setLenient(false);//Evitando datas inválidas, por exemplo: 31/02/2026
        //Guardar o dado do edittext em um campo String
        String dataTexto = dataCampo.getText().toString();
        try{
            this.dat = dataFormatada.parse(dataTexto);//Armazena a data formatada
            return true;//A conversão funcionou
        }catch(ParseException e){
            Toast.makeText(this, "Data Invalida", Toast.LENGTH_SHORT).show();
        }//fim do catch
        return false;
    }//fim do método

    //Esse método o que de fato cadastra no banco de dados
    public void cadastrar(View view){
        this.coletarDadosFormulario(view);//Chamando o método de coleta de dados
        if(this.resultadoVerificacao != true && this.converterData(this.dat) != false){
            this.registro = new Registro(this.plac, this.dataentrad, this.dat, this.datasaid, this.horasaid, this.horaentrad);//Crio o objeto registro

        }//fim do cadastrar

        // Quando clicar no botão Calcular
        findViewById(R.id.idbutton).setOnClickListener(v -> calcular());
    }

    public void calcular() {
        String placaTexto    = placa.getText().toString();
        String dataEntTexto  = dataentrada.getText().toString();
        String horaEntTexto  = horaentrada.getText().toString();
        String dataSaiTexto  = datasaida.getText().toString();
        String horaSaiTexto  = horasaida.getText().toString();

        // Verifica se algum campo está vazio
        if (placaTexto.isEmpty() || dataEntTexto.isEmpty() || horaEntTexto.isEmpty()
                || dataSaiTexto.isEmpty() || horaSaiTexto.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Junta data + hora pra formar um DateTime completo
            // Formato esperado: dd/MM/yyyy e HH:mm
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            formato.setLenient(false); // não aceita datas inválidas

            Date entrada = formato.parse(dataEntTexto + " " + horaEntTexto);
            Date saida   = formato.parse(dataSaiTexto + " " + horaSaiTexto);

            // Verifica se a saída é depois da entrada
            if (saida.before(entrada)) {
                Toast.makeText(this, "Saída não pode ser antes da entrada!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Calcula a diferença em milissegundos e converte pra minutos
            long diferencaMs      = saida.getTime() - entrada.getTime();
            long diferencaMinutos = diferencaMs / (1000 * 60);

            // Regra: menos de 60 minutos = R$5,00 | 60 minutos ou mais = R$10,00 por hora
            double valor;
            long horas = diferencaMinutos / 60;

            if (diferencaMinutos < 60) {
                valor = 5.00;
            } else {
                // Cobra R$10 por hora, arredondando pra cima se tiver fração
                long horasArredondadas = (diferencaMinutos + 59) / 60; // arredonda pra cima
                valor = horasArredondadas * 10.00;
            }

            // Monta a mensagem de resultado
            String mensagem = "Placa: " + placaTexto
                    + "\nTempo: " + horas + "h " + (diferencaMinutos % 60) + "min"
                    + "\nValor a pagar: R$ " + String.format("%.2f", valor);

            Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();

        } catch (ParseException e) {
            Toast.makeText(this, "Data ou hora inválida! Use o formato dd/MM/yyyy e HH:mm", Toast.LENGTH_LONG).show();
        }
    }
}



//fim da class
// }