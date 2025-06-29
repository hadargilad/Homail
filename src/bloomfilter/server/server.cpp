#include <iostream>
#include <sstream>
#include <string>
#include <netinet/in.h>
#include <unistd.h>
#include <sys/socket.h>
#include <cstring>
#include <thread>
#include <mutex>
#include "BloomFilterApp.h"

using namespace std;
std::mutex appMutex; //create mutex object

// Handles communication with a single client using the given socket
void handleClientConnection(int clientSocket, BloomFilterApp* app) {
    char buffer[1024];
    string response;

    while (true) {
    memset(buffer, 0, sizeof(buffer));
    ssize_t bytesRead = read(clientSocket, buffer, sizeof(buffer) - 1);
    if (bytesRead <= 0) break;

    std::string inputLine(buffer);
    std::cout << "Received request: " << inputLine << std::endl;

    std::string response;
    //only one thread at a time can enter this block.
    //As soon as the block ends, the lock is automatically released
    {
        std::lock_guard<std::mutex> lock(appMutex);  // lock before using app
        response = app->processRequest(inputLine);
    }

    send(clientSocket, response.c_str(), response.length(), 0);
    }

    close(clientSocket);  // Close the connection with the client
}

int main(int argc, char* argv[]) {
    if (argc < 4) {
        return -1;
    }

    int serverSocket, clientSocket;
    struct sockaddr_in address;
    int addrlen = sizeof(address);

    // Create a TCP socket
    if ((serverSocket = socket(AF_INET, SOCK_STREAM, 0)) == 0) {
        return -1;
    }

    // Validate port number
    int port = atoi(argv[1]);
    if (port <= 1024 || port > 65535) {
        //cout << "Invalid port number. Please choose a port between 1025 and 65535" << endl;
        return -1;
    }

    // Set up server address to listen on all interfaces and specified port
    address.sin_family = AF_INET;
    address.sin_addr.s_addr = INADDR_ANY;  // Listen on all IP addresses
    address.sin_port = htons(port);
    
    // Bind the socket to the specified IP/port
    if (::bind(serverSocket, (struct sockaddr*)&address, sizeof(address)) < 0) {
        //cout << "Bind failed" << endl;
        return -1;
    }

    // Start listening for incoming connections
    if (listen(serverSocket, 3) < 0) {
        //cout << "Listen failed" << endl;
        return -1;
    }

    // Construct init line string from argv[2] onward
    std::stringstream ss;
    for (int i = 2; i < argc; i++) {
        ss << argv[i];
        if (i < argc - 1) {
            ss << " ";
        }
    }
    std::string initLine = ss.str();

    // Initialize the application logic with command-line arguments
    BloomFilterApp app;
    if(app.readInitLine(initLine)==false){ return -1;}
    app.initializeCommands(); 

    // Main server loop: accept and handle clients one by one
    while (true) {
        clientSocket = accept(serverSocket, (struct sockaddr*)&address, (socklen_t*)&addrlen);
        if (clientSocket < 0) {
            continue; //if accept failed continue to next client
        }

        // create a new thread for each client
          std::thread([clientSocket, &app]() {
        handleClientConnection(clientSocket, &app); //take care of client
        }).detach(); // detach so the thread cleans itself up

    }

    // Close server socket (unreachable in current loop)
    close(serverSocket);
    return 0;
}
