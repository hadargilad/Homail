#include "BloomFilterApp.h"
#include "BloomFilter.h"
#include "StdHash.h"
#include "FileData.h"
#include "IData.h"
#include <iostream>
#include <sstream>
#include <regex>
#include <string>
#include <filesystem>
#include "PostCommand.h"
#include "GetCommand.h"
#include "DeleteCommand.h"

using namespace std;

// Default constructor
BloomFilterApp::BloomFilterApp()
    : m_filter(nullptr) {
    if (!m_filter) {
        // Create a default BloomFilter instance 
        m_filter = new BloomFilter(); 
    }
}


// Destructor
BloomFilterApp::~BloomFilterApp() {
    for (auto& pair : m_commands) {
        delete pair.second;
    }
    delete m_filter;
}

// Bloom filter setter
void BloomFilterApp::setBloomfilter(BloomFilter* filter) {
    m_filter = filter;
}

// Getter
BloomFilter* BloomFilterApp::getFilter() {
    return m_filter;
}
//check if exists previous data
bool BloomFilterApp::firstrun() { 
    return !((std::filesystem::exists("data/bitArray.txt")) && (std::filesystem::exists("data/urlList.txt")));
}
//check if the url is valid
bool BloomFilterApp::isUrlValid(const std::string& url) {
    const std::regex urlRegex(R"(^((https?:\/\/)?([\w\-]+\.)+[\w\-]+(\/[\w\-._~:/?#[\]@!$&'()*+,;=]*)?)$)");
    return std::regex_match(url, urlRegex);
}

void BloomFilterApp::run(const string& initline) {
    // Getting the BloomFilter settings from the user
    if (!readInitLine(initline)) {
        cerr << "Invalid initialization line." << endl;
        return;
    }

    initializeCommands(); // make sure commands are ready

    string line;
    while (getline(cin, line)) {
        string response = processRequest(line);
        cout << response;
    }
}


bool BloomFilterApp::readInitLine(const string& line) {
    stringstream ss(line);
    int size;
    vector<int> hashParams;
     //size ofbloom filter
    if (!(ss >> size)) {//check if size  was recieved
        return false;
    }
    if (size <= 0) { //check if size recieved was valid
        return false;
    }

    // parameters for the the hash function
    int repeat;
    //
    while (ss >> repeat) { //get next number into repeat
        if (repeat <= 0){  //if number wasnt valid return false
            return false;
        }
        hashParams.push_back(repeat); // add to end of vector next parameter
    }

    // if we havent got parametrs to init the hash funcs return false
    if (hashParams.empty()) {
        return false;
    }
    // create the hash functions vector
    vector<IHashfunction*> hashFuncs;
    for (int param : hashParams) {
        hashFuncs.push_back(new StdHash(param)); // if in future there will be other implment change her
    }

    // defines the hash functions
    m_filter->setHashFuncs(hashFuncs);
    m_filter->setnumHashFunctions(hashFuncs.size());

    // Initiate the data 
    IData* data = new FileData("data/bitArray.txt", "data/urlList.txt");
    m_filter->setData(data);

    // if it is the first run init array and set it to zero
    if (firstrun()) {
        m_filter->setBitSize(size);
        m_filter->setBloomfilterArray(new int[size](), size);
    } else {
        // if its not the first run, load the saved array
        m_filter->setBitSize(size);
        int* arr = new int[size]();
        data->loadBitArray(arr, size); // loads the bit array from the file
        m_filter->setBloomfilterArray(arr, size);
    }

    return true; // if init line processed succefully return true
}

void BloomFilterApp::initializeCommands() {
    m_commands["POST"] = new PostCommand(m_filter);
    m_commands["GET"] = new GetCommand(m_filter);
    m_commands["DELETE"] = new DeleteCommand(m_filter);
}

string BloomFilterApp::processRequest(const std::string& inputLine) {
    std::string line = inputLine;
    if (!line.empty() && (line.back() == '\n' || line.back() == '\r')) {
        while (!line.empty() && (line.back() == '\n' || line.back() == '\r')) {
            line.pop_back();
        }
    }

    std::stringstream ss(line);
    std::string command, url;


    if (!(ss >> command >> url)) {
        return "400 Bad Request\n";
    }
    if (!ss.eof()) {
        return "400 Bad Request\n";
    }
    if (!isUrlValid(url)) {
        return "400 Bad Request\n";
    }

    if (m_commands.count(command)) {
        try {
            return m_commands[command]->execute(url);
        } catch (...) {
            return "500 Internal Server Error\n";
        }
    } else {
        return "400 Bad Request\n";
    }
}

