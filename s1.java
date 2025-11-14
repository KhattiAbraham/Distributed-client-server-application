import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicReference;


public class s1 {

    public static void main(String[] args) throws IOException {
        AtomicReference<String>latest = new AtomicReference<>("No result");

        new Thread(() -> {
            try(ServerSocket serversocket = new ServerSocket(5000)){

                Socket socket = serversocket.accept();
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter output = new PrintWriter(socket.getOutputStream(),true);

                String clientMsg;
                while((clientMsg = input.readLine())!=null)
                {
                    System.out.println("Client Connected!");
                    String[] parts = clientMsg.trim().split("\\s+");
                    if(parts.length == 2)
                    {
                        int a = Integer.parseInt(parts[0]);
                        int b = Integer.parseInt(parts[1]);
                        int sum = a + b;
                        String reply = "Sum is : "+sum;
                        output.println(reply);
                        latest.set(reply);
                    }
                    else{
                        output.println("Enter Vaid Numbers");
                    }
                }
            }catch(IOException e)
            {
                e.printStackTrace();
            }
        }).start();

    new Thread(() -> {
        try(ServerSocket httpSocket = new ServerSocket(8080, 0, InetAddress.getByName("127.0.0.1"))){
            while(true){
                Socket client = httpSocket.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                OutputStream out = client.getOutputStream();
                String line;
                while((line = in.readLine())!=null && !line.isEmpty()) {}

                String response = "<html><body><h1>"+latest.get()+"</h1></body></html>";
                String header = "HTTP/1.1 200 OK\r\nContent-Type: text/html\r\nContent-Length: "+response.length()+"\r\n\r\n";
                out.write((header+response).getBytes());
                out.flush();
                client.shutdownOutput();
            }
        }catch(IOException e)
        {
            e.printStackTrace();
        }
    }).start();
    }
    
}
