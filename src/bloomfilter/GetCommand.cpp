#include "GetCommand.h"
using namespace std;
#include <iostream>
#include <string>

string GetCommand::execute(const std::string& url) {
    string response = "200 Ok\n";

    response += "\n";  // Separate header from body

    if (m_filter->mightContain(url)) {
        response += "true";
        if (m_filter->getData()->urlExists(url)) {
            response += " true";
        } else {
            response += " false";
        }
    } else {
        response += "false";
    }

    response += "\n";  
    return response;
}
