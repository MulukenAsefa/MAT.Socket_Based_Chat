
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.Date;

public class Server extends JFrame {
    // GUI components
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JLabel statusLabel;
    
    // Networking components
    private ServerSocket serverSocket;
    private Socket socket;
    private DataInputStream inputFromClient;
    private DataOutputStream outputToClient;

    public static void main(String[] args) {
        new Server();
    }

    public Server() {
        // Basic window setup
        setTitle("Server Chat");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window
        
        // Create the GUI
        createGUI();
        
        // Start the server
        startServer();
        
        // Make window visible
        setVisible(true);
    }

    private void createGUI() {
        // Main layout
        setLayout(new BorderLayout(5, 5));

        // Status label at top
        statusLabel = new JLabel("Waiting for client...");
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        add(statusLabel, BorderLayout.NORTH);

        // Chat area in center
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        // Panel for message field and send button at bottom
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        messageField = new JTextField();
         messageField = new JTextField("Type your message here...");
        messageField.setForeground(Color.RED);
        messageField.setPreferredSize(new Dimension(200, 45)); // Width auto-adjusts in layout, height = 30
        messageField.setEnabled(false);

        // Add placeholder behavior
        messageField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (messageField.getText().equals("Type your message here...")) {
                    messageField.setText("");
                    messageField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (messageField.getText().isEmpty()) {
                    messageField.setForeground(Color.RED);
                    messageField.setText("Type your message here...");
                }
            }
        });
      
                
                
                
                
                
                
                
           sendButton = new JButton("➤");     
                
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Add action listeners
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage()); // Allow Enter key to send
    }

    private void startServer() {
        // Run server in separate thread to keep GUI responsive
        new Thread(() -> {
            try {
                // Start server on port 8000
                serverSocket = new ServerSocket(8000);
                addMessage("Server started on port 8000");

                // Wait for client connection
                socket = serverSocket.accept();
                statusLabel.setText("Client connected!");
                addMessage("Client connected!");

                // Setup input/output streams
                inputFromClient = new DataInputStream(socket.getInputStream());
                outputToClient = new DataOutputStream(socket.getOutputStream());

                // Start receiving messages
                while (true) {
                    String message = inputFromClient.readUTF();
                    addMessage("Client: " + message);
                }

            } catch (IOException e) {
                addMessage("Error: " + e.getMessage());
            }
        }).start();
    }

    private void sendMessage() {
        try {
            // Get message from text field
            String message = messageField.getText().trim();
            
            if (!message.isEmpty()) {
                // Send message to client
                outputToClient.writeUTF(message);
                // Show message in chat area
                addMessage("you: " + message);
                // Clear message field
                messageField.setText("");
            }
        } catch (IOException e) {
            addMessage("Error sending message: " + e.getMessage());
        }
    }

    private void addMessage(String message) {
        // Add message to chat area
        chatArea.append(message + "\n");
        // Scroll to bottom
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
