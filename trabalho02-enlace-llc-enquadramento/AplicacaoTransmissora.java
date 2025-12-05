/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: BaixarImagem.java
* Funcao...........: Classe que baixa a imagem da web.
*************************************************************** */

public class AplicacaoTransmissora {
  private CamadaDeAplicacaoTransmissora cdat;

  /* ***************************************************************
  * Metodo: aplicacaoTransmissora
  * Funcao: Recebe a mensagem e passa para a classe CamadaDeAplicacaoTransmissora.
  * Parametros: String mensagem
  * Retorno: void
  *************************************************************** */
  public void aplicacaoTransmissora(String mensagem) {
    // Instancia a classe CamadaDeAplicacaoTransmissora e passa a mensagem para ela.
    cdat = new CamadaDeAplicacaoTransmissora();
    cdat.camadaDeAplicacaoTransmissora(mensagem);
  } // Fim do metodo aplicacaoTransmissora
} // Fim da classe AplicacaoTransmissora
