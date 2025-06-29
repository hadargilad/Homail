#ifndef ICOMMAND_H
#define ICOMMAND_H

#include <string>
using namespace std;

class ICommand {
public:
    virtual string execute(const std::string& url) = 0;
    virtual ~ICommand() = default;
};

#endif 
