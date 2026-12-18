import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private ServerSocket serverSocket;

    public Server(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }


    public void startServer() {

        try {

            while (!serverSocket.isClosed()){ // делается для того, чтобы сервер всегда работал

                Socket socket = serverSocket.accept(); // ожидает подклюбчения клиента, далее код не выполяется
                System.out.println("New client");
                ClientHandler clientHandler = new ClientHandler(socket); // инициализируем обработчик клиента

                Thread thread = new Thread(clientHandler); // разные потоки для каждого клиента
                thread.start();


            }
            /**
             * то есть логика такая:
             * - запускается сервер
             * - сервер ждет подключения через accept - сколько угодно времени
             * - в момент когда к сереру подключается клиент на сервер приходит запрос что клиент подклбчился к сокету
             * - после того как класс клиента инициализщурется инициализуется клиентХендлер
             * и к каждому клиенту присваивается свой хендлер
             */

        } catch (IOException e) {

        }

    }

    public void closeServerSocket(){
        try{
            if (serverSocket != null){
                serverSocket.close();
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(1235);
        Server server = new Server(serverSocket);
        server.startServer();

    }
}