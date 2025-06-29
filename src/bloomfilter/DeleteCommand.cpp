#include "DeleteCommand.h"
using namespace std;
#include <iostream>
#include <string>


string DeleteCommand :: execute(const std::string& url){
    if(!m_filter->getData()->urlExists(url)){
        return "404 Not Found\n";
    }
    m_filter->getData()->deleteUrl(url);
    return "204 No Content\n";
}