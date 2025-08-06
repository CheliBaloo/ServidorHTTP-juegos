package psp03;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

/**
 *
 * @author Consuelo López Prieto
 */
public class ServidorHTTP extends Thread{
    Socket skCliente; //Socket del cliente
    static final int puerto = 2000; //Puerto de conexión
    String peticion;//Petición que realiza el cliente
    String html; //String con el html a mostrar al cliente
    
    //Para "Adivina el número"
    static int numSecreto = 0;
    static int intentos = 0;
    
    //Para "Lanzamiento de dado"
    static int ptoServidorDado = 0;
    static int ptoClienteDado = 0;
    
    //Para "Piedra, papel o tijeras"
    static int ptoServidorPPT = 0;
    static int ptoClientePPT = 0;
    static final String[] ppt = {"PIEDRA", "PAPEL", "TIJERAS"};
    
    //Constructor del hilo Servidor
    public ServidorHTTP(Socket skCliente){
        this.skCliente = skCliente;
    }
    public static void main(String[] args) {
        try {
            ServerSocket skServer = new ServerSocket(puerto);
            System.out.println("Escuchando en el puerto "+puerto
                    + "\nAccede al servidor a través del enlace 'localhost:"+puerto+"'."
                    + "\n"
                    + "\nPuedes usar los enlaces que se muestran en el navegador o utilizar las rutas:"
                    + "\n/adivina: para jugar a a 'Adivina el Número' "
                    + "\n/dado: para jugar a 'Lanzamiento de Dado'"
                    + "\n/ppt: para jugar a 'Piedra, Papel o Tijeras'"
                    + "\n");
            while(true){ //Estamos a la espera de clientes y procemos sus peticiones a través de hilos.
                Socket skCliente = skServer.accept();
                new ServidorHTTP(skCliente).start();
            }
        } catch (IOException ex) {
            System.out.println("Error en E/S: "+ex.getMessage());
        }
    }
    public void run() {
        InputStreamReader inputStream;
        try {
            //Iniciamos las clases que nos van a ayudar a recibir y enviar informacióna través de flujos
            inputStream = new InputStreamReader(skCliente.getInputStream());
            BufferedReader br = new BufferedReader(inputStream);
            PrintWriter pw = new PrintWriter(skCliente.getOutputStream(), true);
            
            peticion = br.readLine(); //Leemos la petición
            
            peticion = peticion.replaceAll(" ", ""); //Quitamos espacios para poder trabajar mejor con la petición
            
            //PETICIONES GET
            if(peticion.startsWith("GET")){
                //Tomamos el destino de la petición:
                peticion = peticion.substring(3, peticion.lastIndexOf("HTTP"));
                if(peticion.length()==0||peticion.equals("/")){ //Para la página principal
                    System.out.println("Cliente conectado");
                    html = Paginas.html_index;
                    pw.println(Mensajes.lineaInicial_OK);
                    pw.println(Paginas.primeraCabecera);
                    pw.println("Content-Length: "+html.length()+1);
                    pw.println("\n");
                    pw.println(html);
                }else if(peticion.equals("/adivina")){ //Para el juego "Adivina el Número"
                    System.out.println("Cliente jugando a 'Adivina el número'");
                    html = String.format(Paginas.html_adivina, "<p>Introduce un número para comenzar a jugar</p>");
                    pw.println(Mensajes.lineaInicial_OK);
                    pw.println(Paginas.primeraCabecera);
                    pw.println("Content-Length: "+html.length()+1);
                    pw.println("\n");
                    pw.println(html);
                    intentos = 1;
                    numSecreto = new Random().nextInt(100)+1;
                }else if(peticion.equals("/dado")){ //Para el juego de "Lanzamiento de dado"
                    System.out.println("Cliente jugando a 'Lanzamiento de dado'");
                    html = String.format(Paginas.html_dado, "<p>Lanza el dado para comenzar a jugar.</p>");
                    pw.println(Mensajes.lineaInicial_OK);
                    pw.println(Paginas.primeraCabecera);
                    pw.println("Content-Length: "+html.length()+1);
                    pw.println("\n");
                    pw.println(html);
                    ptoServidorDado = 0;
                    ptoClienteDado=0;
                }else if(peticion.equals("/ppt")){ //Para el juego "Piedra, Papel o Tijeras"
                    System.out.println("Cliente jugando a 'Piedra, Papel o Tijeras'");
                    html = String.format(Paginas.html_ppt, "<p>Elige un opción para comenzar a jugar</p>");
                    pw.println(Mensajes.lineaInicial_OK);
                    pw.println(Paginas.primeraCabecera);
                    pw.println("Content-Length: "+html.length()+1);
                    pw.println("\n");
                    pw.println(html);
                    ptoServidorPPT = 0;
                    ptoClientePPT=0;
                }else{ //Cualquier otra ruta, dará lugar a pantalla de error
                    html = Paginas.html_notFound;
                    pw.println(Mensajes.lineaInicial_NotFound);
                    pw.println(Paginas.primeraCabecera);
                    pw.println("Content-Length: "+html.length()+1);
                    pw.println("\n");
                    pw.println(html);
                }
                
                //PETICIONES POST
            }else if(peticion.startsWith("POST")){
                peticion = peticion.substring(4, peticion.lastIndexOf("HTTP"));
                if (peticion.equals("/adivina")) { //Si el cliente envía su número a través del juego "Adivina"
                    adivina(br, pw);
                }else if (peticion.equals("/dado")) { //Si el cliente pulsa el botón en el juego de "Lanzar dado"
                    dado(br, pw);
                }else if (peticion.equals("/ppt")) { //Si el cliente selecciona botón en "PPT"
                    ppt(br, pw);
                }
            }
        } catch (IOException ex) {
            System.out.println("Error en E/S: " + ex.getMessage());
        }
        
    }
    
    //Método para controlar el juego de adivinar el número
    private void adivina(BufferedReader br, PrintWriter pw) throws IOException {
        String mensaje = "";
        String linea;
        String resultado = "";
        
        //Primero debemos recoger el mensaje:
            //Saltamos las líneas de cabecera y estado
        while ((linea = br.readLine()) != null && !linea.isEmpty()) {
            // Salta las líneas de cabecera
        }
            //Leemos el cuerpo del mensaje
        while(br.ready()){
            mensaje += (char)br.read();
        }
        //En caso de que se haya pulsado el botón de reinicio
        if(mensaje.startsWith("reinicio")){
            System.out.println("'Adivina': juego reinciado.");
            //Reiniciamos el juego
            html = String.format(Paginas.html_adivina, "<p>Introduce un número para comenzar a jugar</p>");
            intentos = 1;
            numSecreto = new Random().nextInt(100)+1;
        }else{ //Si no, se leerá el número envíado
            try{
                int num = Integer.parseInt(mensaje.split("=")[1]);
                //Se compara con el número secreto y envíamos respuesta
                if(num<numSecreto){
                    resultado= "<p>Intento "+ intentos + ": El número secreto es mayor.</p>";
                    intentos ++;
                    html = String.format(Paginas.html_adivina, resultado);
                }else if(num>numSecreto){
                    resultado= "<p>Intento "+ intentos + ": El número secreto es menor.</p>";
                    intentos++;
                    html = String.format(Paginas.html_adivina, resultado);
                }else{ //Si gana
                    System.out.println("'Adivina': Cliente adivinó el número.");
                    resultado= "<p>¡ENHORABUENA! Has acertado. Intentos necesarios: " + intentos+"</p>";
                    html = String.format(Paginas.html_adivina_reinicio, resultado);
                }
            }catch(ArrayIndexOutOfBoundsException ex){ //En caso de que no introduzca ningún número en el input, saltará el error al hacer el split. Comunicamos al cliente
                resultado = "<p>¡ERROR! Debes introducir un número.</p>";
                html = String.format(Paginas.html_adivina, resultado);
            }
            if(intentos >10){ //Si pierde
                System.out.println("'Adivina': Cliente no adivinó el número.");
                resultado = "<p>Se han acabado todos los intentos. El número secreto era: " +numSecreto+"</p>";
                html = String.format(Paginas.html_adivina_reinicio, resultado);
            }
        }

        pw.println(Mensajes.lineaInicial_OK);
        pw.println(Paginas.primeraCabecera);
        pw.println("Content-Length: "+html.length()+1);
        pw.println("\n");
        pw.println(html);
        
    }
    //Método para controlar el jeugo de "Lanzamiento de dado"
    private void dado(BufferedReader br, PrintWriter pw) throws IOException {
        String mensaje = "";
        String linea;
        //Primero debemos recoger el mensaje
        while ((linea = br.readLine()) != null && !linea.isEmpty()) {
            // Salta las líneas de cabecera
        }
        while(br.ready()){
            mensaje += (char)br.read();
        }
        //Y procesamos el cuerpo del mensaje
        if(mensaje.startsWith("reinicio")){ //Para el reinicio del juego
            System.out.println("'Dado': juego reinciado.");
            html = String.format(Paginas.html_dado, "<p>Lanza el dado para comenzar a jugar.</p>");
            ptoServidorDado = 0;
            ptoClienteDado = 0;
        }else{ //Para lanzamiento del dado
            int lanzServidor = new Random().nextInt(6)+1;
            int lanzCliente = new Random().nextInt(6)+1;
            String resultado = "";

            //Evaluamos los lanzamientos y recogemos los resultados
            if(lanzServidor > lanzCliente){
                ptoServidorDado++;
                resultado = String.format("<p>Perdite esta ronda. Tu dado: %d - Dado del servidor: %d</p>", lanzCliente, lanzServidor);
            }else if(lanzServidor < lanzCliente){
                ptoClienteDado++; 
                resultado = String.format("<p>Ganaste esta ronda. Tu dado: %d - Dado del servidor: %d</p>", lanzCliente, lanzServidor);
            }else
                resultado = String.format("<p>Empate. Tu dado: %d - Dado del servidor: %d</p>", lanzCliente, lanzServidor);
            
            //Actualizamos el marcador y lo añadimos al resultado de salida
            String marcador = String.format(Paginas.marcador, ptoClienteDado, ptoServidorDado);
            resultado += marcador;
            
            //Si se han jugado todas las rondas, sin contar empates. Comprobamos quién ha ganado y lo añadimos al mensaje de salida al cliente
            if(ptoServidorDado+ptoClienteDado >= 5){
                if(ptoServidorDado>ptoClienteDado){
                    System.out.println("'Dado': Servidor gana.");
                    resultado += "<h3>Lo siento, has perdido el juego.</h3>" ;
                }else{
                    System.out.println("'Dado': Cliente gana.");
                    resultado += "<h3>¡Enhorabuena, has ganado!</h3>";
                }
                    html = String.format(Paginas.html_dado_reinicio, resultado);
            }else
                html = String.format(Paginas.html_dado, resultado);
        }
        pw.println(Mensajes.lineaInicial_OK);
        pw.println(Paginas.primeraCabecera);
        pw.println("Content-Length: "+html.length()+1);
        pw.println("\n");
        pw.println(html);
    }
    
    //Método para jugar a "Piedra, Papel y Tijeras" 
    private void ppt(BufferedReader br, PrintWriter pw) throws IOException {
        String mensaje = "";
        String linea;
        String resultado = "";
        //Primero debemos recoger el mensaje
        while ((linea = br.readLine()) != null && !linea.isEmpty()) {
            // Salta las líneas de cabecera
        }
        while(br.ready()){
            mensaje += (char)br.read();
        }
        //Y procesamos la peticion
        if(mensaje.startsWith("reinicio")){ //Para reinciar el juego
            System.out.println("'PPT': juego reinciado.");
            html = String.format(Paginas.html_ppt, "<p>Elige un opción para comenzar a jugar</p>");
            ptoServidorPPT = 0;
            ptoClientePPT = 0;
        }else{ //En caso de elegir opción en el juego.
            String eleccion = mensaje.split("=")[1]; //Comprobamos la elección
            String eleccionServ = ppt[new Random().nextInt(3)]; //hacemos que el servidor elija
            //Evaluamos elecciones y guardamos el resultado en su variable:
            if((eleccion.equals("PIEDRA")&&eleccionServ.equals("PAPEL")) //Si el servidor gana:
                    ||eleccion.equals("PAPEL")&&eleccionServ.equals("TIJERAS")
                    ||eleccion.equals("TIJERAS")&&eleccionServ.equals("PIEDRA")){
                ptoServidorPPT++;
                resultado = String.format("<p>Has perdido esta ronda. %s vs %s</p>", eleccion, eleccionServ);
            }else if((eleccion.equals("PIEDRA")&&eleccionServ.equals("TIJERAS")) //Si el cliente gana
                    ||eleccion.equals("PAPEL")&&eleccionServ.equals("PIEDRA")
                    ||eleccion.equals("TIJERAS")&&eleccionServ.equals("PAPEL")){
                ptoClientePPT++;
                resultado = String.format("<p>Has ganado esta ronda. %s vs %s</p>", eleccion, eleccionServ);
            }else{ //Si hay empate
                resultado = String.format("<p>Empate. %s vs %s</p>", eleccion, eleccionServ);
            }
            //Registramos resultado en marcador y lo añadimos al resultado a mostrar al cliente
            String marcador = String.format(Paginas.marcador, ptoClientePPT, ptoServidorPPT);
            resultado += marcador;
            
            html = String.format(Paginas.html_ppt, resultado);
            
            if(ptoServidorPPT+ptoClientePPT >=5){ //Si se han jugado todas las rondas, se anuncia el ganador al cliente y se muestra pantalla para reinciar el juego
                if(ptoServidorPPT>ptoClientePPT){
                    System.out.println("'PPT': Servidor gana");
                    resultado += "<h3>Lo siento, has perdido contra el servidor.</h3>";
                }else{
                    System.out.println("'PPT': Cliente gana");
                    resultado += "<h3>¡Enhorabuena, has ganado contra el servidor!</h3>";
                }
                html = String.format(Paginas.html_ppt_reinicio, resultado);
            }
        }
        pw.println(Mensajes.lineaInicial_OK);
        pw.println(Paginas.primeraCabecera);
        pw.println("Content-Length: "+html.length()+1);
        pw.println("\n");
        pw.println(html);
    }
}
