#ifndef GETCOMMAND_H
#define GETCOMMAND_H

#include "ICommand.h"
#include "BloomFilter.h"

class GetCommand : public ICommand {
private:
    BloomFilter* m_filter;

public:
    GetCommand(BloomFilter* filter)
        : m_filter(filter) {}

    string execute(const std::string& url) override;
};

#endif // GETCOMMAND_H
