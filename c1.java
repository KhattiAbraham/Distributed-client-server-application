import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicReference;

public class c1{
    public static void main(String[] args) throws IOException
    {
        AtomicReference<String>latest = new AtomicReference<>("No result");

        new Thread(()->{
            try(ServerSocket httpSocket =  new ServerSocket(8081, 0, InetAddress.getByName("127.0.0.1"))){

                while(true){
                    Socket client = httpSocket.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    OutputStream out = client.getOutputStream();

                    String line;
                    while((line = in.readLine())!=null && !line.isEmpty()){}

                    String response = "<html><body><h1> Client replied: "+latest.get()+"</h1></body></html>";
                    String header = "HTTP/1.1 200 OK\r\nContent-Type: text/html\r\nContent-Length: "+response.length()+"\r\n\r\n";
                    out.write((header+response).getBytes());
                    out.flush();
                    client.shutdownOutput();

                }}
            catch(IOException e){
                e.printStackTrace();
            }
        }).start();

        Socket socket = new Socket("192.168.1.10", 5000);
        BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

        while(true)
        {
            System.out.println("Enter 2 Numbers: ");
            String cinput = console.readLine();

            output.println(cinput);
            latest.set(cinput);

            String serverMsg = input.readLine();
            System.out.println("Server: "+serverMsg);
        }
    }
}