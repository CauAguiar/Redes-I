/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: BaixarImagem.java
* Funcao...........: Classe que baixa a imagem da web.
*************************************************************** */

public class AplicacaoHost1 {
  private CamadaDeAplicacaoHost1 cdat;

  /* ***************************************************************
  * Metodo: aplicacaoTransmissora
  * Funcao: Recebe a mensagem e passa para a classe CamadaDeAplicacaoHost1.
  * Parametros: String mensagem
  * Retorno: void
  *************************************************************** */
  public void aplicacaoTransmissora(String mensagem) {
    // Instancia a classe CamadaDeAplicacaoHost1 e passa a mensagem para ela.
    cdat = new CamadaDeAplicacaoHost1();
    cdat.camadaDeAplicacaoTransmissora(mensagem);
  } // Fim do metodo aplicacaoTransmissora
} // Fim da classe AplicacaoHost1
