import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Client extends JFrame {
    // GUI components
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton connectButton;
    private JButton sendButton;
    private JTextField serverField;
    private JLabel statusLabel;

    // Networking components
    private Socket socket;
    private DataInputStream fromServer;
    private DataOutputStream toServer;

    public static void main(String[] args) {
        new Client();
    }

    public Client() {
        setTitle("Simple Client Chat");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window
        createGUI();
        setVisible(true);
    }

    private void createGUI() {
        setLayout(new BorderLayout(5, 5));

        // Top panel for connection
        JPanel topPanel = new JPanel(new FlowLayout());
        serverField = new JTextField("localhost",10);
        connectButton = new JButton("Connect");
        statusLabel = new JLabel("Not Connected");

        topPanel.add(new JLabel("Server:"));
        topPanel.add(serverField);
        topPanel.add(connectButton);
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Chat area in center
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel for messages
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
//for the text field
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
        sendButton.setEnabled(false);

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Add action listeners
        connectButton.addActionListener(e -> connectToServer());
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage()); // Press Enter to send
    }

    private void connectToServer() {
        if (socket == null || socket.isClosed()) {
            try {
                socket = new Socket(serverField.getText(), 8000);
                fromServer = new DataInputStream(socket.getInputStream());
                toServer = new DataOutputStream(socket.getOutputStream());

                statusLabel.setText("Connected!");
                messageField.setEnabled(true);
                sendButton.setEnabled(true);
                connectButton.setText("Disconnect");
                serverField.setEnabled(false);

                startReceivingMessages();

            } catch (IOException e) {
                addMessage("Connection error: " + e.getMessage());
            }
        } else {
            disconnectFromServer();
        }
    }

    private void disconnectFromServer() {
        try {
            if (socket != null) {
                socket.close();
            }
            statusLabel.setText("Not Connected");
            messageField.setEnabled(false);
            sendButton.setEnabled(false);
            connectButton.setText("Connect");
            serverField.setEnabled(true);
            addMessage("Disconnected from server");

        } catch (IOException e) {
            addMessage("Error disconnecting: " + e.getMessage());
        }
    }

    private void startReceivingMessages() {
        new Thread(() -> {
            try {
                while (socket != null && !socket.isClosed()) {
                    String message = fromServer.readUTF();
                    addMessage("Server: " + message);
                }
            } catch (IOException e) {
                if (!socket.isClosed()) {
                    addMessage("Connection lost!");
                    disconnectFromServer();
                }
            }
        }).start();
    }

    private void sendMessage() {
        try {
            String message = messageField.getText().trim();
            if (!message.isEmpty() && !message.equals("Type your message here...")) {
                toServer.writeUTF(message);
                addMessage("You: " + message);
                messageField.setText("");
            }
        } catch (IOException e) {
            addMessage("Error sending message: " + e.getMessage());
            disconnectFromServer();
        }
    }

    private void addMessage(String message) {
        chatArea.append(message + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
