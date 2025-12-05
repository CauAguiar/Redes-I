/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 25/05/2024
* Nome.............: ManipularBits.java
* Funcao...........: Classe que manipula os bits de um inteiro.
*************************************************************** */

public class ManipularBits {

  /* ***************************************************************
  * Metodo: adicionarBit1
  * Funcao: Metodo que adiciona um bit 1 na posicao especificada
  * Parametros: int valor, int posicao
  * Retorno: int
  *************************************************************** */
  // Adicionar um bit na posicao especificada
  public static int adicionarBit1(int valor, int posicao) {
    valor |= (1 << posicao);
    return valor;
  } // fim do metodo adicionarBit1

  /* ***************************************************************
  * Metodo: adicionarBit0
  * Funcao: Metodo que adiciona um bit 0 na posicao especificada
  * Parametros: int valor, int posicao
  * Retorno: int
  *************************************************************** */
  public static int adicionarBit0(int valor, int posicao) {
    // Criar uma mascara com todos os bits definidos para 1, exceto o bit na posicao especificada
    int mascara = ~(1 << posicao);

    // Aplicar a mascara para definir o bit na posicao especificada como 0
    valor &= mascara;

    return valor;
  } // fim do metodo adicionarBit0

  /* ***************************************************************
  * Metodo: lerBit
  * Funcao: Metodo que le o valor do bit na posicao especificada
  * Parametros: int valor, int posicao
  * Retorno: int
  *************************************************************** */
  // Ler o valor do bit na posicao especificada
  public static int lerBit(int valor, int posicao) {
    return (valor >> posicao) & 1;
  } // fim do metodo lerBit

  /* ***************************************************************
  * Metodo: lerBits
  * Funcao: Metodo que le os bits na posicao especificada
  * Parametros: int valor, int posicao, int numeroDeBits
  * Retorno: int
  *************************************************************** */
  // Ler os bits na posicao especificada
  public static int lerBits(int valor, int posicao, int numeroDeBits) {
    // Deslocamento necessario para alinhar os bits a direita
    int quantidadeParaDeslocar = posicao + 1 - numeroDeBits;
    // Mascara para extrair os bits desejados
    int mascara = (1 << numeroDeBits) - 1;
    // Aplicando o deslocamento e a mascara para extrair os bits
    return (valor >> quantidadeParaDeslocar) & mascara;
  } // fim do metodo lerBits

  /* ***************************************************************
  * Metodo: removerBit
  * Funcao: Metodo que remove um bit na posicao especificada
  * Parametros: int valor, int posicao
  * Retorno: int
  *************************************************************** */
  // Remover o bit na posicao especificada
  public int removerBit(int valor, int posicao) {
    valor &= ~(1 << posicao);
    return valor;
  } // fim do metodo removerBit

  /* ***************************************************************
  * Metodo: deslocarParaEsquerda
  * Funcao: Metodo que realiza um shift para a esquerda
  * Parametros: int valor, int quantidade
  * Retorno: int
  *************************************************************** */
  // Realizar um shift para a esquerda
  public static int deslocarParaEsquerda(int valor, int quantidade) {
    valor <<= quantidade;
    return valor;
  } // fim do metodo deslocarParaEsquerda

  /* ***************************************************************
  * Metodo: deslocarParaDireita
  * Funcao: Metodo que realiza um shift para a direita
  * Parametros: int valor, int quantidade
  * Retorno: int
  *************************************************************** */
  // Realizar um shift para a direita
  public static int deslocarParaDireita(int valor, int quantidade) {
    valor >>>= quantidade;
    return valor;
  } // fim do metodo deslocarParaDireita

  /* ***************************************************************
  * Metodo: checarBytesOcupados
  * Funcao: Metodo que verifica quais dos 32 bits estao ocupados
  * Parametros: int valor
  * Retorno: int
  *************************************************************** */
  // Verificar quais dos 32 bits estao ocupados
  public static int checarBytesOcupados(int valor) {
    int bytesOcupados = 0;
    for (int i = 0; i < Integer.SIZE / 8; i++) {
      // Verifica se todos os 8 bits do byte atual estao zerados
      boolean byteOcupado = false;
      for (int j = 0; j < 8; j++) {
        if (((valor >> (i * 8 + j)) & 1) == 1) {
          byteOcupado = true;
          break;
        } // fim do if
      } // fim do for
      if (byteOcupado) {
        bytesOcupados++;
      } // fim do if
    } // fim do for
    return bytesOcupados;
  } // fim do metodo checarBytesOcupados

  /* ***************************************************************
  * Metodo: posicaoByteEsquerdo
  * Funcao: Metodo que verifica a posicao do byte mais a esquerda
  * Parametros: int valor
  * Retorno: int
  *************************************************************** */
  public static int posicaoByteEsquerdo(int valor) {
    for (int i = Integer.SIZE / 8 - 1; i >= 0; i--) {
      for (int j = 7; j >= 0; j--) {
        if (((valor >> (i * 8 + j)) & 1) == 1) {
          return (i + 1);
        } // fim do if
      } // fim do for
    } // fim do for
    return 0; // Retorna 0 se nenhum byte estiver ocupado
  } // fim do metodo posicaoByteEsquerdo

  /* ***************************************************************
  * Metodo: mostrarBits
  * Funcao: Metodo que exibe a sequencia de bits de um inteiro
  * Parametros: int valor
  * Retorno: String
  *************************************************************** */
  // Imprimir a sequencia de bits
  public static String mostrarBits(int valor) {
    StringBuilder bits = new StringBuilder();

    // Cria um valor inteiro com 1 no bit mais a esquerda e 0s em outros locais
    int mascara = 1 << 31; // 31

    // Para cada bit, exibe 0 ou 1
    for (int bit = 1; bit <= 32; bit++) {
      // Utiliza displayMask para isolar o bit
      bits.append((valor & mascara) == 0 ? '0' : '1');

      valor <<= 1; // Desloca o valor uma posicao para a esquerda

      if (bit % 8 == 0) {
        bits.append(' '); // Exibe espaco a cada 8 bits
      } // fim do if
    } // fim do for
    return bits.toString();
  } // fim do metodo mostrarBits

  /* ***************************************************************
  * Metodo: inserirBits
  * Funcao: Metodo que insere os bits de um ASCII em um array de 32 bits
  * Parametros: int array, int ascii
  * Retorno: int
  *************************************************************** */
  public static int inserirBits(int array, int ascii) {
    int mascara = 1; // Mascara para verificar cada bit do ASCII

    for (int i = 0; i < 8; i++) {
      int bit = (ascii & mascara) == 0 ? 0 : 1;
      array |= bit << ((0 + i)); // Inserindo o bit no local correto do array de 32 bits
      mascara <<= 1;
    } // fim do for

    return array;
  } // fim do metodo inserirBits

  /* ***************************************************************
  * Metodo: inserirBitsPos
  * Funcao: Metodo que insere os bits de um ASCII em um array de 32 bits
  * Parametros: int array, int ascii, int startPos
  * Retorno: int
  *************************************************************** */
  public static int inserirBitsPos(int array, int ascii, int startPos) {
    int mascara = 1; // Mascara para verificar cada bit do ASCII
    int tamanho = checarBytesOcupados(ascii) * 8;

    for (int i = 0; i < tamanho; i++) {
      int bit = (ascii & mascara) == 0 ? 0 : 1;
      array |= bit << (startPos + i); // Inserindo o bit no local correto do array de 32 bits
      mascara <<= 1;
    } // fim do for

    return array;
  } // fim do metodo inserirBits

  /* ***************************************************************
  * Metodo: zerarBytes
  * Funcao: Metodo que zera os bits de um array de 32 bits
  * Parametros: int array, int startPos, int endPos
  * Retorno: int
  *************************************************************** */
  public static int zerarBytes(int array, int startPos, int endPos) {
    // Mascara para definir os bits entre startPos e endPos como 0
    int mascara = ~(((1 << (endPos - startPos + 1)) - 1) << startPos);

    // Aplicar a mascara para zerar os bits desejados
    array &= mascara;

    return array;
  } // fim do metodo zerarBytes
} // fim da classe ManipularBits
