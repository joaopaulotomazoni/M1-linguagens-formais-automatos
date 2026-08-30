/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package buscapadraoweb;

import buscaweb.CapturaRecursosWeb;
import java.util.ArrayList;

/**
 *
 * @author Santiago
 */
public class Main {

    // busca char em vetor e retorna indice
    public static int get_char_ref (char[] vet, char ref ){
        for (int i=0; i<vet.length; i++ ){
            if (vet[i] == ref){
                return i;
            }
        }
        return -1;
    }

    // busca string em vetor e retorna indice
    public static int get_string_ref (String[] vet, String ref ){
        for (int i=0; i<vet.length; i++ ){
            if (vet[i].equals(ref)){
                return i;
            }
        }
        return -1;
    }

    

    //retorna o próximo estado, dado o estado atual e o símbolo lido
    public static int proximo_estado(char[] alfabeto, int[][] matriz,int estado_atual,char simbolo){
        int simbol_indice = get_char_ref(alfabeto, simbolo);
        if (simbol_indice != -1){
            return matriz[estado_atual][simbol_indice];
        }else{
            return -1;
        }
    }

    /*
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        //instancia e usa objeto que captura código-fonte de páginas Web
        String[] sites = new String[3];
        sites[0]="https://www.carrofipe.com.br/consultar-modelo-carro-pela-placa";
        sites[1]="https://consultaplacabrasil.com/ferramentas/identificador-placa";
        sites[2]="https://www.confereplaca.com.br";

        for(String site: sites){
            CapturaRecursosWeb crw = new CapturaRecursosWeb();
            crw.getListaRecursos().add(site);
            ArrayList<String> listaCodigos = crw.carregarRecursos();
    
            String codigoHTML = listaCodigos.get(0);
    
            //mapa do alfabeto: letras maiúsculas e dígitos
            char[] alfabeto = new char[36];
            for (int i = 0; i < 26; i++) {
                alfabeto[i] = (char) ('A' + i);
            }
            for (int i = 0; i < 10; i++) {
                alfabeto[26 + i] = (char) ('0' + i);
            }
    
    
            //mapa de estados
            String[] estados = new String[8];
            for (int i = 0; i < estados.length; i++) {
                estados[i] = "q" + i;
            }
    
            String estado_inicial = "q0";
    
            String[] estados_finais = new String[1];
            estados_finais[0] = "q7";
    
            int[][] matriz = new int[estados.length][alfabeto.length];
    
            for (int i = 0; i < matriz.length; i++) {
                for (int j = 0; j < matriz[i].length; j++) {
                    matriz[i][j] = -1;
                }
            }
    
            for (char letra = 'A'; letra <= 'Z'; letra++) {
                matriz[get_string_ref(estados, "q0")][get_char_ref(alfabeto, letra)] = get_string_ref(estados, "q1");
                matriz[get_string_ref(estados, "q1")][get_char_ref(alfabeto, letra)] = get_string_ref(estados, "q2");
                matriz[get_string_ref(estados, "q2")][get_char_ref(alfabeto, letra)] = get_string_ref(estados, "q3");
                matriz[get_string_ref(estados, "q4")][get_char_ref(alfabeto, letra)] = get_string_ref(estados, "q5");
            }
    
            for (char numero = '0'; numero <= '9'; numero++) {
                matriz[get_string_ref(estados, "q3")][get_char_ref(alfabeto, numero)] = get_string_ref(estados, "q4");
                matriz[get_string_ref(estados, "q4")][get_char_ref(alfabeto, numero)] = get_string_ref(estados, "q5");
                matriz[get_string_ref(estados, "q5")][get_char_ref(alfabeto, numero)] = get_string_ref(estados, "q6");
                matriz[get_string_ref(estados, "q6")][get_char_ref(alfabeto, numero)] = get_string_ref(estados, "q7");
            }
            
            int estado = get_string_ref (estados, estado_inicial);
            int estado_anterior = -1;
            ArrayList<String> palavras_reconhecidas = new ArrayList();
            String palavra = "";
            //varre o código-fonte de um código
            for (int i=0; i<codigoHTML.length(); i++){
                estado_anterior = estado;
                estado = proximo_estado(alfabeto, matriz, estado, codigoHTML.charAt(i));
                //se o não há transição
                if (estado == -1){
                    //pega estado inicial
                    estado = get_string_ref(estados, estado_inicial);
                    // se o estado anterior foi um estado final
                    if (get_string_ref(estados_finais, estados[estado_anterior]) != -1){
                        //se a palavra não é vazia adiciona palavra reconhecida
                        if (palavra.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")){
                            palavras_reconhecidas.add(palavra);
                        }
                        // se ao analisar este caracter não houve transição
                        // teste-o novamente, considerando que o estado seja inicial
                        i--;
                    }
                    //zera palavra
                    palavra = "";
                }else{
                    //se houver transição válida, adiciona caracter a palavra
                    palavra += codigoHTML.charAt(i);
                }
            }

            System.out.println("\nSite: " + site);
            //foreach no Java para exibir todas as palavras reconhecidas
            for (String p: palavras_reconhecidas){
                System.out.println (p);
            }
            System.out.println("----------------------------------------------");
        }


    }



}
