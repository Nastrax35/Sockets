import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * ClientHandler запускается на сервере и дальнейшее общение идет именно через ClientHandler
 * сервер хранит clientHandler и дает им возможность общаться между собой
 */
public class ClientHandler implements Runnable{

    public static ArrayList<ClientHandler> clientHandlers = new ArrayList<>(); // создаем множество клиентов из-за того что static то для каждого клмента
    // будет использоваться один и тот же список а не создаваться новй каждый раз
    private Socket socket; // соединение для кадого клиента
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String clientUsername;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            /**
             * client (bufferedWriter) -> clientHandler(BufferedReader)
             * clientHandler(bufferedWriter) -> client(bufferedReader)
             */
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())); // отправляем данные к клиенту
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream())); // получаем данные от клиента
            this.clientUsername = bufferedReader.readLine(); //
            clientHandlers.add(this); // - this - объект clientHandler
            broadcastMessage("SERVER: " + clientUsername + " подключился");
        } catch (IOException e) {
            closeEverything(socket, bufferedReader, bufferedWriter);
        }
    }

    @Override
    public void run() {
        String messageFromClient;

        while (socket.isConnected()) {
            try {
                messageFromClient = bufferedReader.readLine();
                broadcastMessage(messageFromClient);
            } catch (IOException e) {
                closeEverything(socket, bufferedReader, bufferedWriter);
                break;
            }
        }
    }

    public void broadcastMessage (String messageToSend) {
        for (ClientHandler clientHandler : clientHandlers) {
            try {
                /**
                 * выполняем проверку ссылается ли clientHandler (то есть текущий элемент списка) на this, то есть экземпляр этого класса
                 */
                if (clientHandler != this) {
                    clientHandler.bufferedWriter.write(messageToSend); // пишем только в том случае если clientHandlerы не совпадают
                    clientHandler.bufferedWriter.newLine();
                    clientHandler.bufferedWriter.flush();
                }
            } catch (IOException e) {
                closeEverything(socket, bufferedReader, bufferedWriter);
            }
        }
    }

    public void removeClientHandler() {
        clientHandlers.remove(this);
        broadcastMessage("SERVER: " + clientUsername + " вышел");
    }

    public void closeEverything(Socket socket, BufferedReader bufferedReader, BufferedWriter bufferedWriter) {
        removeClientHandler();
        try {
            if (bufferedReader != null) {
                bufferedReader.close();
            }
            if (bufferedWriter != null) {
                bufferedWriter.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}