#ifndef BLOOMFILTERAPP_H
#define BLOOMFILTERAPP_H

#include <string>
#include <map>
#include "BloomFilter.h"
#include "IData.h"
#include "IHashfunction.h"
#include "ICommand.h"  // include the command interface
#include <vector>
using namespace std;

class BloomFilterApp {
private:
    BloomFilter* m_filter;
    map<string, ICommand*> m_commands;  

public:
    BloomFilterApp();
    ~BloomFilterApp();

    void setBloomfilter(BloomFilter* filter);
    bool firstrun();
    static bool isUrlValid(const std::string& url);
    BloomFilter* getFilter();

    bool readInitLine(const string& line);
    void mainLoop();
    void run(const string& initline);

    void initializeCommands();
    string processRequest(const std::string& inputLine);
};

#endif // BLOOMFILTERAPP_H
