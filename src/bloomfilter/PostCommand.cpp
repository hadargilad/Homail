#include "PostCommand.h"
using namespace std;
#include <iostream>
#include <string>
using namespace std;

string PostCommand :: execute(const std::string& url){
    m_filter->getData()->addUrl(url);
    m_filter->updateArray(url);
    return "201 Created\n";
}