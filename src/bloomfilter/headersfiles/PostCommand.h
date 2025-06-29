#ifndef POSTCOMMAND_H
#define POSTCOMMAND_H

#include "ICommand.h"
#include "BloomFilter.h"

class PostCommand : public ICommand {
private:
    BloomFilter* m_filter;

public:
    PostCommand(BloomFilter* filter)
        : m_filter(filter) {}

    string execute(const std::string& url) override;
};

#endif // POSTCOMMAND_H

